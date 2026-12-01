import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

TOOLS = Path(__file__).resolve().parents[1] / "tools"
TOOL = TOOLS / "checkpoint_manifest.py"
sys.path.insert(0, str(TOOLS))
import checkpoint_manifest


class CheckpointManifestTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        self.checkpoint = self.root / "checkpoint"
        self.checkpoint.mkdir()
        (self.checkpoint / "model.safetensors").write_bytes(b"weights-one")
        (self.checkpoint / "config.json").write_text('{"hidden_size": 1024}\n', encoding="utf-8")
        self.manifest = self.root / "manifest.json"

    def tearDown(self):
        self.temp.cleanup()

    def run_tool(self, *args):
        return subprocess.run(
            [sys.executable, str(TOOL), *map(str, args)],
            capture_output=True,
            text=True,
            check=False,
        )

    def create_manifest(self):
        return self.run_tool(
            "create",
            "--checkpoint-dir", self.checkpoint,
            "--output", self.manifest,
            "--backup-id", "npe-conversation-g001",
            "--storage-uri", "oci://namespace/bucket/npe/checkpoints",
            "--variant", "conversation",
            "--generation", "1",
            "--base-model", "model/base",
            "--tokenizer", "model/tokenizer",
        )

    def test_create_and_verify(self):
        created = self.create_manifest()
        self.assertEqual(created.returncode, 0, created.stderr)
        payload = json.loads(self.manifest.read_text(encoding="utf-8"))
        self.assertEqual(payload["storage"]["upload_status"], "pending")
        self.assertEqual(len(payload["artifacts"]), 2)
        verified = self.run_tool("verify", "--manifest", self.manifest, "--checkpoint-dir", self.checkpoint)
        self.assertEqual(verified.returncode, 0, verified.stderr)

    def test_changed_file_is_detected(self):
        created = self.create_manifest()
        self.assertEqual(created.returncode, 0, created.stderr)
        (self.checkpoint / "model.safetensors").write_bytes(b"weights-two")
        verified = self.run_tool("verify", "--manifest", self.manifest, "--checkpoint-dir", self.checkpoint)
        self.assertNotEqual(verified.returncode, 0)
        self.assertIn("SHA-256 mismatch", verified.stderr)

    def test_storage_credentials_and_traversal_are_rejected(self):
        with self.assertRaises(ValueError):
            checkpoint_manifest.safe_storage_uri("oci://user:secret@namespace/bucket/path")
        with self.assertRaises(ValueError):
            checkpoint_manifest.safe_storage_uri("oci://namespace/bucket/path?token=secret")
        with self.assertRaises(ValueError):
            checkpoint_manifest.safe_relative("../escape")

    def test_invalid_variant_is_rejected(self):
        with self.assertRaises(ValueError):
            checkpoint_manifest.validate_manifest({
                "schema_version": 1,
                "backup_id": "npe-invalid-001",
                "kind": "external_artifact",
                "source": {"repository": "local"},
                "checkpoint": {"variant": "invalid", "generation": 0},
                "storage": {"object_prefix": "oci://namespace/bucket/prefix", "upload_status": "pending"},
                "artifacts": [{
                    "path": "model.safetensors",
                    "size_bytes": 1,
                    "sha256": "0" * 64,
                    "storage": "external_object_storage",
                    "storage_uri": "oci://namespace/bucket/prefix/model.safetensors",
                }],
            })

    def test_sensitive_filename_is_rejected(self):
        (self.checkpoint / "credentials.json").write_text('{"access_token":"not-real"}', encoding="utf-8")
        with self.assertRaises(ValueError):
            checkpoint_manifest.scan_checkpoint(
                self.checkpoint, "oci://namespace/bucket/npe", "npe-conversation-g001"
            )


if __name__ == "__main__":
    unittest.main(verbosity=2)
