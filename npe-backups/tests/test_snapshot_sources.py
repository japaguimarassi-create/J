import json
import os
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

TOOLS = Path(__file__).resolve().parents[1] / "tools"
TOOL = TOOLS / "snapshot_sources.py"
sys.path.insert(0, str(TOOLS))
import snapshot_sources


class SnapshotSourcesTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        self.source = self.root / "source"
        self.vault = self.root / "vault"
        (self.source / "npe-cloud" / "config").mkdir(parents=True)
        (self.source / "npe").mkdir()
        (self.vault / "npe-backups" / "registry").mkdir(parents=True)
        (self.vault / "npe-backups" / "snapshots").mkdir(parents=True)
        (self.vault / "npe-backups" / "registry" / "index.json").write_text(json.dumps({
            "schema_version": 1,
            "repository": "japaguimarassi-create/J",
            "branch": "npe/backup-vault",
            "snapshots": [],
            "external_artifacts": [],
        }), encoding="utf-8")
        (self.source / "README.md").write_text("# NPE\\n", encoding="utf-8")
        (self.source / "npe-cloud" / "config" / "providers.yaml").write_text("provider: oracle\\n", encoding="utf-8")
        (self.source / "npe" / "model.py").write_text("print('npe')\\n", encoding="utf-8")
        (self.source / "npe" / ".env").write_text("TOKEN=example-only\\n", encoding="utf-8")
        (self.source / "npe" / "credentials.json").write_text('{"token":"not-real"}', encoding="utf-8")
        (self.source / "npe" / "weights.safetensors").write_bytes(b"weights")
        self.commit = "a" * 40

    def tearDown(self):
        self.temp.cleanup()

    def run_tool(self, *args):
        return subprocess.run(
            [sys.executable, str(TOOL), *map(str, args)],
            capture_output=True,
            text=True,
            check=False,
        )

    def test_snapshot_filters_sensitive_and_binary_files_then_verifies(self):
        result = snapshot_sources.build_snapshot(self.source, self.vault, "test-source-branch", self.commit)
        self.assertEqual(result["status"], "created")
        verified = snapshot_sources.verify_snapshot(self.vault, result["snapshot_id"])
        self.assertEqual(verified["status"], "verified")
        self.assertEqual(verified["files_checked"], 3)
        manifest = json.loads(
            (self.vault / "npe-backups" / "snapshots" / result["snapshot_id"] / "manifest.json").read_text(encoding="utf-8")
        )
        omitted = manifest["omitted_summary"]
        self.assertGreaterEqual(omitted.get("sensitive-filename", 0), 2)
        self.assertGreaterEqual(omitted.get("non-text-or-unapproved-extension", 0), 1)

    def test_duplicate_source_commit_is_idempotently_skipped(self):
        first = snapshot_sources.build_snapshot(self.source, self.vault, "test-source-branch", self.commit)
        second = snapshot_sources.build_snapshot(self.source, self.vault, "test-source-branch", self.commit)
        self.assertEqual(first["status"], "created")
        self.assertEqual(second["status"], "skipped_duplicate")
        self.assertEqual(second["snapshot_id"], "SKIPPED")

    def test_tampering_is_detected(self):
        result = snapshot_sources.build_snapshot(self.source, self.vault, "test-source-branch", self.commit)
        target = self.vault / "npe-backups" / "snapshots" / result["snapshot_id"] / "files" / "README.md"
        target.write_text("# tampered\\n", encoding="utf-8")
        with self.assertRaises(ValueError):
            snapshot_sources.verify_snapshot(self.vault, result["snapshot_id"])

    def test_snapshot_verifier_rejects_symlink(self):
        result = snapshot_sources.build_snapshot(self.source, self.vault, "test-source-branch", self.commit)
        snapshot_dir = self.vault / "npe-backups" / "snapshots" / result["snapshot_id"]
        link = snapshot_dir / "files" / "npe" / "linked.py"
        link.symlink_to(snapshot_dir / "files" / "npe" / "model.py")
        with self.assertRaisesRegex(ValueError, "symlink"):
            snapshot_sources.verify_snapshot(self.vault, result["snapshot_id"])

    def test_no_eligible_sources_refuses_empty_snapshot(self):
        for path in (self.source / "README.md", self.source / "npe-cloud" / "config" / "providers.yaml", self.source / "npe" / "model.py"):
            path.unlink()
        with self.assertRaises(ValueError):
            snapshot_sources.build_snapshot(self.source, self.vault, "test-source-branch", self.commit)

    def test_github_output_receives_snapshot_id(self):
        output = self.root / "github-output.txt"
        result = snapshot_sources.build_snapshot(self.source, self.vault, "test-source-branch", self.commit, output)
        self.assertIn(f"snapshot_id={result['snapshot_id']}", output.read_text(encoding="utf-8"))


if __name__ == "__main__":
    unittest.main(verbosity=2)
