#!/usr/bin/env python3
from __future__ import annotations

import argparse
import json
import re
import shutil
import subprocess
import sys
import tempfile
from datetime import datetime, timezone
from pathlib import Path
from urllib.parse import urlparse

MAX_GITHUB_ARCHIVE_BYTES = 1 * 1024 * 1024
DEFAULT_BRANCH = "npe/backup-vault"


def run_git(args: list[str], cwd: Path, capture: bool = True) -> str:
    result = subprocess.run(
        ["git", *args],
        cwd=cwd,
        text=True,
        stdout=subprocess.PIPE if capture else None,
        stderr=subprocess.PIPE if capture else None,
        check=False
    )
    if result.returncode != 0:
        details = (result.stderr or "").strip() if capture else "git command failed"
        raise RuntimeError(details or "git command failed")
    return (result.stdout or "").strip()


def utc_now() -> str:
    return datetime.now(timezone.utc).replace(microsecond=0).isoformat().replace("+00:00", "Z")


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Publish a verified small NPE backup bundle to the dedicated GitHub backup branch."
    )
    parser.add_argument("--repo-root", required=True, help="Local clone with a configured Git remote")
    parser.add_argument("--bundle-dir", required=True, help="Directory containing the .tar.gz and manifest")
    parser.add_argument("--backup-id", required=True)
    parser.add_argument("--remote", default="origin")
    parser.add_argument("--branch", default=DEFAULT_BRANCH)
    parser.add_argument("--publish", action="store_true", help="Actually clone, commit and push the backup")
    args = parser.parse_args()

    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]{2,79}", args.backup_id):
        raise ValueError("backup-id must contain 3-80 safe characters")
    if args.branch != DEFAULT_BRANCH:
        raise ValueError(f"publishing is restricted to {DEFAULT_BRANCH}")

    repo_root = Path(args.repo_root).resolve(strict=True)
    bundle_dir = Path(args.bundle_dir).resolve(strict=True)
    tool = repo_root / "npe-backups" / "tools" / "npe_backup.py"
    if not tool.is_file():
        raise ValueError("NPE backup tool was not found in repo-root")

    manifest_path = bundle_dir / (args.backup_id + ".manifest.json")
    if not manifest_path.is_file():
        raise ValueError("backup manifest not found")
    with manifest_path.open("r", encoding="utf-8") as stream:
        manifest = json.load(stream)
    if manifest.get("backup_id") != args.backup_id or manifest.get("kind") != "archive_bundle":
        raise ValueError("manifest identity or kind does not match")
    archive_info = manifest.get("archive", {})
    archive_name = archive_info.get("file", "")
    if not archive_name or Path(archive_name).name != archive_name:
        raise ValueError("unsafe archive filename in manifest")
    archive_path = bundle_dir / archive_name
    if not archive_path.is_file() or archive_path.is_symlink():
        raise ValueError("backup archive is missing or unsafe")
    archive_size = archive_path.stat().st_size
    if archive_size > MAX_GITHUB_ARCHIVE_BYTES:
        raise ValueError(
            "archive exceeds the 1 MiB GitHub branch limit; store it in object storage and keep only its manifest in GitHub"
        )

    sidecar = bundle_dir / (archive_name + ".sha256")
    if not sidecar.is_file():
        raise ValueError("SHA-256 sidecar is missing")
    expected_sidecar = archive_info.get("sha256", "") + "  " + archive_name
    if sidecar.read_text(encoding="ascii").strip() != expected_sidecar:
        raise ValueError("SHA-256 sidecar does not match the backup manifest")

    verify = subprocess.run(
        [sys.executable, str(tool), "verify", "--manifest", str(manifest_path)],
        text=True,
        capture_output=True,
        check=False
    )
    if verify.returncode != 0:
        raise ValueError("backup verification failed: " + verify.stderr.strip())

    remote_url = run_git(["remote", "get-url", args.remote], repo_root)
    author_name_result = subprocess.run(
        ["git", "config", "user.name"], cwd=repo_root,
        text=True, capture_output=True, check=False
    )
    author_email_result = subprocess.run(
        ["git", "config", "user.email"], cwd=repo_root,
        text=True, capture_output=True, check=False
    )
    author_name = author_name_result.stdout.strip() if author_name_result.returncode == 0 else ""
    author_email = author_email_result.stdout.strip() if author_email_result.returncode == 0 else ""
    if args.publish and (not author_name or not author_email):
        raise ValueError("configure git user.name and user.email in repo-root before publishing")
    parsed = urlparse(remote_url)
    if parsed.scheme in ("http", "https") and (parsed.username or parsed.password):
        raise ValueError("remote URL contains embedded credentials; use Git Credential Manager or SSH instead")
    branch_ref = f"refs/heads/{args.branch}"
    remote_branch = run_git(["ls-remote", "--heads", args.remote, branch_ref], repo_root)
    if not remote_branch:
        raise ValueError("remote backup branch does not exist; create it before publishing")

    plan = {
        "backup_id": args.backup_id,
        "branch": args.branch,
        "archive": archive_name,
        "archive_size_bytes": archive_size,
        "manifest": manifest_path.name,
        "verified": True,
        "publish_requested": args.publish
    }
    if not args.publish:
        print(json.dumps({"status": "dry_run", **plan}, indent=2))
        return 0

    with tempfile.TemporaryDirectory(prefix="npe-backup-publish-") as temporary:
        worktree = Path(temporary) / "repo"
        clone = subprocess.run(
            ["git", "clone", "--quiet", "--depth", "1", "--single-branch",
             "--branch", args.branch, remote_url, str(worktree)],
            cwd=repo_root,
            text=True,
            capture_output=True,
            check=False
        )
        if clone.returncode != 0:
            raise RuntimeError("could not clone the backup branch with the configured Git credentials")

        archive_target_dir = worktree / "npe-backups" / "archives" / args.backup_id
        if archive_target_dir.exists():
            raise FileExistsError("backup ID already exists in the GitHub backup branch")
        archive_target_dir.mkdir(parents=True)
        shutil.copy2(archive_path, archive_target_dir / archive_name)
        shutil.copy2(manifest_path, archive_target_dir / manifest_path.name)
        shutil.copy2(sidecar, archive_target_dir / sidecar.name)

        index_path = worktree / "npe-backups" / "registry" / "index.json"
        index = json.loads(index_path.read_text(encoding="utf-8"))
        known_ids = {item.get("backup_id") for item in index.get("snapshots", [])}
        if args.backup_id in known_ids:
            raise FileExistsError("backup ID already exists in the registry")
        index.setdefault("snapshots", []).append({
            "backup_id": args.backup_id,
            "kind": "archive_bundle",
            "status": "stored_in_github_branch",
            "manifest": f"npe-backups/archives/{args.backup_id}/{manifest_path.name}",
            "description": "Verified small source backup bundle.",
            "artifact_count": len(manifest.get("artifacts", [])),
            "includes_model_weights": False,
            "includes_datasets": False
        })
        index["updated_at_utc"] = utc_now()[:10]
        index_path.write_text(json.dumps(index, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

        target_manifest = archive_target_dir / manifest_path.name
        target_verify = subprocess.run(
            [sys.executable, str(tool), "verify", "--manifest", str(target_manifest)],
            text=True,
            capture_output=True,
            check=False
        )
        if target_verify.returncode != 0:
            raise ValueError("copied archive failed post-copy verification")

        relative_paths = [
            f"npe-backups/archives/{args.backup_id}",
            "npe-backups/registry/index.json"
        ]
        run_git(["add", *relative_paths], worktree)
        status = run_git(["status", "--porcelain"], worktree)
        if not status:
            raise ValueError("no changes to publish")
        run_git([
            "-c", f"user.name={author_name}",
            "-c", f"user.email={author_email}",
            "commit", "-m", f"Add verified NPE backup {args.backup_id}"
        ], worktree)
        commit = run_git(["rev-parse", "HEAD"], worktree)
        run_git(["push", args.remote, f"HEAD:{branch_ref}"], worktree)

    print(json.dumps({
        "status": "published",
        **plan,
        "commit": commit
    }, indent=2))
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except (OSError, ValueError, RuntimeError, FileExistsError, json.JSONDecodeError) as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        raise SystemExit(1)
