import json
import shutil
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
BACKUP_TOOL = ROOT / "npe-backups" / "tools" / "npe_backup.py"
PUBLISHER = ROOT / "npe-backups" / "tools" / "publish_small_backup.py"


class PublishSmallBackupTests(unittest.TestCase):
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory()
        self.root = Path(self.temporary.name)
        self.bare = self.root / "remote.git"
        self.repo = self.root / "repo"
        self.bundle_dir = self.root / "bundles"

        subprocess.run(["git", "init", "--bare", str(self.bare)], check=True, capture_output=True)
        subprocess.run(["git", "clone", str(self.bare), str(self.repo)], check=True, capture_output=True)
        self.git("checkout", "-b", "npe/backup-vault")
        self.git("config", "user.name", "NPE Backup Test")
        self.git("config", "user.email", "npe-backup-test@example.invalid")

        tools_dir = self.repo / "npe-backups" / "tools"
        registry_dir = self.repo / "npe-backups" / "registry"
        tools_dir.mkdir(parents=True)
        registry_dir.mkdir(parents=True)
        shutil.copy2(BACKUP_TOOL, tools_dir / "npe_backup.py")
        shutil.copy2(PUBLISHER, tools_dir / "publish_small_backup.py")
        (self.repo / "npe-backups" / ".gitignore").write_text(
            "*.tar.gz\n!archives/**/*.tar.gz\n", encoding="utf-8"
        )
        (registry_dir / "index.json").write_text(
            json.dumps({"schema_version": 1, "snapshots": []}, indent=2) + "\n",
            encoding="utf-8"
        )

        self.git("add", ".")
        self.git("commit", "-m", "initialize backup branch")
        self.git("push", "-u", "origin", "npe/backup-vault")

        source = self.root / "source"
        source.mkdir()
        (source / "README.md").write_text("# NPE backup test\n", encoding="utf-8")
        packed = subprocess.run(
            [
                sys.executable, str(BACKUP_TOOL), "pack",
                "--source", str(source),
                "--output", str(self.bundle_dir),
                "--backup-id", "publisher-test-001"
            ],
            capture_output=True,
            text=True,
            check=False
        )
        self.assertEqual(packed.returncode, 0, packed.stderr)

    def tearDown(self):
        self.temporary.cleanup()

    def git(self, *args):
        return subprocess.run(
            ["git", *args],
            cwd=self.repo,
            capture_output=True,
            text=True,
            check=True
        )

    def run_publisher(self, publish=False):
        command = [
            sys.executable, str(PUBLISHER),
            "--repo-root", str(self.repo),
            "--bundle-dir", str(self.bundle_dir),
            "--backup-id", "publisher-test-001"
        ]
        if publish:
            command.append("--publish")
        return subprocess.run(command, capture_output=True, text=True, check=False)

    def test_dry_run_does_not_change_remote_branch(self):
        before = subprocess.run(
            ["git", "--git-dir", str(self.bare), "rev-parse", "refs/heads/npe/backup-vault"],
            capture_output=True, text=True, check=True
        ).stdout.strip()
        result = self.run_publisher()
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertIn('"status": "dry_run"', result.stdout)
        after = subprocess.run(
            ["git", "--git-dir", str(self.bare), "rev-parse", "refs/heads/npe/backup-vault"],
            capture_output=True, text=True, check=True
        ).stdout.strip()
        self.assertEqual(before, after)

    def test_publish_pushes_archive_and_updates_registry(self):
        result = self.run_publisher(publish=True)
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertIn('"status": "published"', result.stdout)

        archive = subprocess.run(
            [
                "git", "--git-dir", str(self.bare), "show",
                "refs/heads/npe/backup-vault:npe-backups/archives/publisher-test-001/publisher-test-001.tar.gz"
            ],
            capture_output=True,
            check=True
        )
        self.assertGreater(len(archive.stdout), 0)

        registry = subprocess.run(
            [
                "git", "--git-dir", str(self.bare), "show",
                "refs/heads/npe/backup-vault:npe-backups/registry/index.json"
            ],
            capture_output=True,
            text=True,
            check=True
        )
        data = json.loads(registry.stdout)
        self.assertEqual(data["snapshots"][0]["backup_id"], "publisher-test-001")

    def test_duplicate_backup_id_is_rejected(self):
        first = self.run_publisher(publish=True)
        self.assertEqual(first.returncode, 0, first.stderr)
        second = self.run_publisher(publish=True)
        self.assertNotEqual(second.returncode, 0)
        self.assertIn("already exists", second.stderr)


if __name__ == "__main__":
    unittest.main(verbosity=2)
