import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

TOOL = Path(__file__).resolve().parents[1] / "tools" / "npe_backup.py"
sys.path.insert(0, str(TOOL.parent))
import npe_backup


class BackupToolTests(unittest.TestCase):
    def run_tool(self, *args):
        return subprocess.run(
            [sys.executable, str(TOOL), *map(str, args)],
            capture_output=True,
            text=True,
            check=False
        )

    def create_source(self, root):
        source = root / "source"
        source.mkdir()
        (source / "README.md").write_text("# NPE\n", encoding="utf-8")
        (source / "main.py").write_text("print('ok')\n", encoding="utf-8")
        (source / ".env").write_text("API_TOKEN=never-back-up\n", encoding="utf-8")
        (source / "credentials.yaml").write_text("password: 'example-only-secret-value'\n", encoding="utf-8")
        (source / "weights.safetensors").write_bytes(b"model-weights-placeholder")
        (source / "nested").mkdir()
        (source / "nested" / "config.yaml").write_text("epochs: 2\n", encoding="utf-8")
        return source

    def test_pack_verify_restore_and_filter_sensitive_files(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            source = self.create_source(root)
            output = root / "backup"
            restored = root / "restored"

            packed = self.run_tool(
                "pack", "--source", source, "--output", output,
                "--backup-id", "npe-test-001"
            )
            self.assertEqual(packed.returncode, 0, packed.stderr)

            manifest_path = output / "npe-test-001.manifest.json"
            manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
            included = {item["path"] for item in manifest["artifacts"]}
            omitted = {item["path"] for item in manifest["omitted"]}

            self.assertIn("README.md", included)
            self.assertIn("nested/config.yaml", included)
            self.assertIn(".env", omitted)
            self.assertIn("credentials.yaml", omitted)
            self.assertIn("weights.safetensors", omitted)

            verified = self.run_tool("verify", "--manifest", manifest_path)
            self.assertEqual(verified.returncode, 0, verified.stderr)

            restored_result = self.run_tool(
                "restore", "--manifest", manifest_path,
                "--destination", restored
            )
            self.assertEqual(restored_result.returncode, 0, restored_result.stderr)
            self.assertEqual(
                (restored / "README.md").read_text(encoding="utf-8"),
                "# NPE\n"
            )
            self.assertFalse((restored / ".env").exists())
            self.assertFalse((restored / "weights.safetensors").exists())

    def test_archive_tampering_is_detected(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            source = self.create_source(root)
            output = root / "backup"
            packed = self.run_tool(
                "pack", "--source", source, "--output", output,
                "--backup-id", "npe-test-002"
            )
            self.assertEqual(packed.returncode, 0, packed.stderr)

            archive = output / "npe-test-002.tar.gz"
            with archive.open("ab") as stream:
                stream.write(b"tampered")

            verified = self.run_tool(
                "verify", "--manifest",
                output / "npe-test-002.manifest.json"
            )
            self.assertNotEqual(verified.returncode, 0)
            self.assertIn("archive size does not match manifest", verified.stderr)

    def test_restore_refuses_overwrite_by_default(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            source = self.create_source(root)
            output = root / "backup"
            destination = root / "restored"
            packed = self.run_tool(
                "pack", "--source", source, "--output", output,
                "--backup-id", "npe-test-003"
            )
            self.assertEqual(packed.returncode, 0, packed.stderr)

            first = self.run_tool(
                "restore", "--manifest", output / "npe-test-003.manifest.json",
                "--destination", destination
            )
            self.assertEqual(first.returncode, 0, first.stderr)

            second = self.run_tool(
                "restore", "--manifest", output / "npe-test-003.manifest.json",
                "--destination", destination
            )
            self.assertNotEqual(second.returncode, 0)
            self.assertIn("target already exists", second.stderr)

    def test_git_snapshot_verification(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            source_file = root / "source.txt"
            data = b"verified snapshot\\n"
            source_file.write_bytes(data)
            manifest = {
                "schema_version": 1,
                "backup_id": "npe-git-test-001",
                "kind": "source_snapshot",
                "artifacts": [{
                    "path": "source.txt",
                    "size_bytes": len(data),
                    "git_blob_sha1": npe_backup.git_blob_sha1(data)
                }]
            }
            manifest_path = root / "manifest.json"
            manifest_path.write_text(json.dumps(manifest), encoding="utf-8")

            good = self.run_tool(
                "verify-git", "--manifest", manifest_path,
                "--repo-root", root
            )
            self.assertEqual(good.returncode, 0, good.stderr)

            source_file.write_bytes(b"modified\\n")
            bad = self.run_tool(
                "verify-git", "--manifest", manifest_path,
                "--repo-root", root
            )
            self.assertNotEqual(bad.returncode, 0)
            self.assertIn("Git blob SHA-1 mismatch", bad.stderr)

    def test_path_traversal_is_rejected(self):
        for value in ("../escape", "/absolute/path", "folder/../../escape"):
            with self.subTest(value=value):
                with self.assertRaises(ValueError):
                    npe_backup.safe_relative_path(value)


if __name__ == "__main__":
    unittest.main(verbosity=2)
