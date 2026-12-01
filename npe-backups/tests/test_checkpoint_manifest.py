import hashlib
import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
from types import SimpleNamespace

TOOLS = Path(__file__).resolve().parents[1] / "tools"
TOOL = TOOLS / "checkpoint_manifest.py"
OCI_TOOL = TOOLS / "oci_checkpoint_storage.py"
sys.path.insert(0, str(TOOLS))
import checkpoint_manifest
import oci_checkpoint_storage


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
            "--agent-id", "C-001",
            "--parent-ids", "C-000,C-002",
            "--base-model", "model/base",
            "--tokenizer", "model/tokenizer",
        )

    def test_create_and_verify(self):
        created = self.create_manifest()
        self.assertEqual(created.returncode, 0, created.stderr)
        payload = json.loads(self.manifest.read_text(encoding="utf-8"))
        self.assertEqual(payload["storage"]["upload_status"], "pending")
        self.assertEqual(len(payload["artifacts"]), 2)
        self.assertEqual(payload["checkpoint"]["agent_id"], "C-001")
        self.assertEqual(payload["lineage"]["parent_ids"], ["C-000", "C-002"])
        verified = self.run_tool("verify", "--manifest", self.manifest, "--checkpoint-dir", self.checkpoint)
        self.assertEqual(verified.returncode, 0, verified.stderr)

    def test_changed_file_is_detected(self):
        created = self.create_manifest()
        self.assertEqual(created.returncode, 0, created.stderr)
        (self.checkpoint / "model.safetensors").write_bytes(b"weights-two")
        verified = self.run_tool("verify", "--manifest", self.manifest, "--checkpoint-dir", self.checkpoint)
        self.assertNotEqual(verified.returncode, 0)
        self.assertIn("SHA-256 mismatch", verified.stderr)

    def test_extra_file_is_detected(self):
        created = self.create_manifest()
        self.assertEqual(created.returncode, 0, created.stderr)
        (self.checkpoint / "unexpected.safetensors").write_bytes(b"extra")
        verified = self.run_tool("verify", "--manifest", self.manifest, "--checkpoint-dir", self.checkpoint)
        self.assertNotEqual(verified.returncode, 0)
        self.assertIn("not recorded in manifest", verified.stderr)

    def test_storage_credentials_and_traversal_are_rejected(self):
        with self.assertRaises(ValueError):
            checkpoint_manifest.safe_storage_uri("oci://user:secret@namespace/bucket/path")
        with self.assertRaises(ValueError):
            checkpoint_manifest.safe_storage_uri("oci://namespace/bucket/path?token=secret")
        with self.assertRaises(ValueError):
            checkpoint_manifest.safe_relative("../escape")

    def test_object_uri_must_match_manifest_bucket_and_prefix(self):
        manifest = {
            "schema_version": 1,
            "backup_id": "npe-invalid-001",
            "kind": "external_artifact",
            "source": {"repository": "local"},
            "checkpoint": {"variant": "conversation", "generation": 0, "base_model": "base", "tokenizer": "tok"},
            "storage": {"provider": "oci", "object_prefix": "oci://namespace/bucket/prefix", "upload_status": "pending", "remote_readback_verified": False},
            "artifacts": [{
                "path": "model.safetensors",
                "size_bytes": 1,
                "sha256": "0" * 64,
                "storage": "external_object_storage",
                "storage_uri": "oci://other/bucket/prefix/npe-invalid-001/model.safetensors",
            }],
        }
        with self.assertRaises(ValueError):
            checkpoint_manifest.validate_manifest(manifest)

    def test_sensitive_filename_is_rejected(self):
        (self.checkpoint / "credentials.json").write_text('{"access_token":"not-real"}', encoding="utf-8")
        with self.assertRaises(ValueError):
            checkpoint_manifest.scan_checkpoint(
                self.checkpoint, "oci://namespace/bucket/npe", "npe-conversation-g001"
            )

    def test_secret_in_python_source_is_rejected(self):
        (self.checkpoint / "settings.py").write_text(
            "API_KEY = 'abcdefghijklmnop1234567890'\n",
            encoding="utf-8",
        )
        with self.assertRaisesRegex(ValueError, "secret content"):
            checkpoint_manifest.scan_checkpoint(
                self.checkpoint, "oci://namespace/bucket/npe", "npe-conversation-g001"
            )

    def test_bearer_token_in_yaml_is_rejected(self):
        (self.checkpoint / "service.yaml").write_text(
            "authorization: Bearer abcdefghijklmnopqrstuvwxyz0123456789\n",
            encoding="utf-8",
        )
        with self.assertRaisesRegex(ValueError, "secret content"):
            checkpoint_manifest.scan_checkpoint(
                self.checkpoint, "oci://namespace/bucket/npe", "npe-conversation-g001"
            )


class FakeRaw:
    def __init__(self, data):
        self.data = data

    def stream(self, chunk_size, decode_content=False):
        for offset in range(0, len(self.data), chunk_size):
            yield self.data[offset:offset + chunk_size]

    def close(self):
        return None


class FakeNotFoundError(Exception):
    status = 404


class FakeOciClient:
    def __init__(self):
        self.objects = {}

    def head_object(self, namespace, bucket, key):
        if (namespace, bucket, key) not in self.objects:
            raise FakeNotFoundError("not found")
        return SimpleNamespace(status=200)

    def get_object(self, namespace, bucket, key):
        data = self.objects[(namespace, bucket, key)]
        return SimpleNamespace(data=SimpleNamespace(raw=FakeRaw(data)))


class FakeUploadManager:
    def __init__(self, client):
        self.client = client

    def upload_file(self, namespace, bucket, key, file_path, **kwargs):
        self.client.objects[(namespace, bucket, key)] = Path(file_path).read_bytes()


class OciCheckpointStorageTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        self.checkpoint = self.root / "checkpoint"
        self.checkpoint.mkdir()
        self.weight = self.checkpoint / "adapter.safetensors"
        self.weight.write_bytes(b"adapter-weights")
        digest = hashlib.sha256(b"adapter-weights").hexdigest()
        self.manifest = {
            "backup_id": "npe-programming-g001",
            "storage": {"object_prefix": "oci://namespace/bucket/npe/checkpoints"},
            "artifacts": [{
                "path": "adapter.safetensors",
                "size_bytes": len(b"adapter-weights"),
                "sha256": digest,
                "storage_uri": "oci://namespace/bucket/npe/checkpoints/npe-programming-g001/adapter.safetensors",
            }],
        }

    def tearDown(self):
        self.temp.cleanup()

    def test_upload_and_readback_verify(self):
        client = FakeOciClient()
        uploader = FakeUploadManager(client)
        count, total = oci_checkpoint_storage.upload_and_verify(client, uploader, self.manifest, self.checkpoint)
        self.assertEqual(count, 1)
        self.assertEqual(total, len(b"adapter-weights"))

    def test_remote_corruption_is_detected(self):
        client = FakeOciClient()
        client.objects[("namespace", "bucket", "npe/checkpoints/npe-programming-g001/adapter.safetensors")] = b"corrupt"
        with self.assertRaises(ValueError):
            oci_checkpoint_storage.verify_remote(client, self.manifest)

    def test_object_uri_is_parsed_safely(self):
        self.assertEqual(
            oci_checkpoint_storage.object_coordinates("oci://namespace/bucket/path/to/object"),
            ("namespace", "bucket", "path/to/object"),
        )
        with self.assertRaises(ValueError):
            oci_checkpoint_storage.object_coordinates("oci://user:secret@namespace/bucket/path")

    def test_download_streams_and_hashes_before_acceptance(self):
        client = FakeOciClient()
        client.objects[("namespace", "bucket", "npe/checkpoints/npe-programming-g001/adapter.safetensors")] = b"adapter-weights"
        target = self.root / "restored.safetensors"
        response = client.get_object("namespace", "bucket", "npe/checkpoints/npe-programming-g001/adapter.safetensors")
        digest, size = oci_checkpoint_storage.stream_sha256(response, target)
        self.assertEqual(size, len(b"adapter-weights"))
        self.assertEqual(digest, self.manifest["artifacts"][0]["sha256"])
        self.assertEqual(target.read_bytes(), b"adapter-weights")


if __name__ == "__main__":
    unittest.main(verbosity=2)
