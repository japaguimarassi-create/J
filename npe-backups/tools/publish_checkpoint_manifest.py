#!/usr/bin/env python3
from __future__ import annotations

import argparse
import json
import shutil
import subprocess
import sys
import tempfile
from datetime import datetime, timezone
from pathlib import Path
from urllib.parse import urlparse

sys.path.insert(0, str(Path(__file__).resolve().parent))
import checkpoint_manifest

DEFAULT_BRANCH = "npe/backup-vault"


def run_git(args: list[str], cwd: Path) -> str:
    result = subprocess.run(
        ["git", *args],
        cwd=cwd,
        text=True,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        check=False,
    )
    if result.returncode != 0:
        raise RuntimeError((result.stderr or "git command failed").strip())
    return (result.stdout or "").strip()


def utc_date() -> str:
    return datetime.now(timezone.utc).date().isoformat()


def main() -> int:
    parser = argparse.ArgumentParser(description="Publish only an NPE checkpoint manifest to the backup branch.")
    parser.add_argument("--repo-root", required=True)
    parser.add_argument("--manifest", required=True)
    parser.add_argument("--checkpoint-dir", required=True)
    parser.add_argument("--remote", default="origin")
    parser.add_argument("--branch", default=DEFAULT_BRANCH)
    parser.add_argument("--publish", action="store_true")
    args = parser.parse_args()

    if args.branch != DEFAULT_BRANCH:
        raise ValueError(f"publishing is restricted to {DEFAULT_BRANCH}")
    repo_root = Path(args.repo_root).resolve(strict=True)
    manifest_path = Path(args.manifest).resolve(strict=True)
    checkpoint_dir = Path(args.checkpoint_dir).resolve(strict=True)
    manifest = checkpoint_manifest.load_manifest(manifest_path)

    verify = subprocess.run(
        [
            sys.executable,
            str(Path(__file__).with_name("checkpoint_manifest.py")),
            "verify",
            "--manifest", str(manifest_path),
            "--checkpoint-dir", str(checkpoint_dir),
        ],
        text=True,
        capture_output=True,
        check=False,
    )
    if verify.returncode != 0:
        raise ValueError("local checkpoint verification failed: " + verify.stderr.strip())

    backup_id = manifest["backup_id"]
    destination = f"npe-backups/external/{backup_id}/manifest.json"
    plan = {
        "status": "dry_run",
        "backup_id": backup_id,
        "variant": manifest["checkpoint"]["variant"],
        "manifest_path": destination,
        "artifact_count": len(manifest["artifacts"]),
        "total_bytes": sum(item["size_bytes"] for item in manifest["artifacts"]),
        "branch": DEFAULT_BRANCH,
        "publish_requested": args.publish,
        "weights_uploaded_by_this_tool": False,
    }
    if not args.publish:
        print(json.dumps(plan, indent=2))
        return 0

    remote_url = run_git(["remote", "get-url", args.remote], repo_root)
    parsed = urlparse(remote_url)
    if parsed.scheme in {"http", "https"} and (parsed.username or parsed.password):
        raise ValueError("remote URL contains embedded credentials; use Git Credential Manager or SSH")
    name = subprocess.run(["git", "config", "user.name"], cwd=repo_root, text=True, capture_output=True, check=False)
    email = subprocess.run(["git", "config", "user.email"], cwd=repo_root, text=True, capture_output=True, check=False)
    if name.returncode != 0 or email.returncode != 0 or not name.stdout.strip() or not email.stdout.strip():
        raise ValueError("configure git user.name and user.email before publishing")

    with tempfile.TemporaryDirectory(prefix="npe-manifest-publish-") as temporary:
        worktree = Path(temporary) / "repo"
        clone = subprocess.run(
            ["git", "clone", "--quiet", "--depth", "1", "--single-branch", "--branch", DEFAULT_BRANCH, remote_url, str(worktree)],
            cwd=repo_root,
            text=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            check=False,
        )
        if clone.returncode != 0:
            raise RuntimeError("could not clone backup branch with configured Git credentials")

        target = worktree / destination
        if target.exists():
            raise FileExistsError(f"backup manifest already exists: {backup_id}")
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(manifest_path, target)

        index_path = worktree / "npe-backups" / "registry" / "index.json"
        index = json.loads(index_path.read_text(encoding="utf-8"))
        external = index.setdefault("external_artifacts", [])
        if any(item.get("backup_id") == backup_id for item in external):
            raise FileExistsError(f"backup ID already exists in registry: {backup_id}")
        remote_verified = (
            manifest["storage"]["upload_status"] == "verified"
            and manifest["storage"]["remote_readback_verified"] is True
            and manifest.get("verification", {}).get("status") == "remote_verified"
        )
        external.append({
            "backup_id": backup_id,
            "kind": "external_artifact",
            "status": "remote_verified" if remote_verified else "manifest_only_upload_pending",
            "manifest": destination,
            "variant": manifest["checkpoint"]["variant"],
            "artifact_count": len(manifest["artifacts"]),
            "total_bytes": sum(item["size_bytes"] for item in manifest["artifacts"]),
            "storage_provider": manifest["storage"]["provider"],
            "object_prefix": manifest["storage"]["object_prefix"],
            "remote_readback_verified": remote_verified,
        })
        index["updated_at_utc"] = utc_date()
        index_path.write_text(json.dumps(index, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

        copied = checkpoint_manifest.load_manifest(target)
        if copied["backup_id"] != backup_id:
            raise ValueError("copied manifest identity check failed")
        run_git(["add", destination, "npe-backups/registry/index.json"], worktree)
        if not run_git(["status", "--porcelain"], worktree):
            raise ValueError("no manifest changes to publish")
        run_git([
            "-c", f"user.name={name.stdout.strip()}",
            "-c", f"user.email={email.stdout.strip()}",
            "commit", "-m", f"Register NPE checkpoint manifest {backup_id}",
        ], worktree)
        commit = run_git(["rev-parse", "HEAD"], worktree)
        run_git(["push", args.remote, f"HEAD:refs/heads/{DEFAULT_BRANCH}"], worktree)

    print(json.dumps({**plan, "status": "manifest_published", "commit": commit}, indent=2))
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except (OSError, ValueError, RuntimeError, FileExistsError, json.JSONDecodeError) as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        raise SystemExit(1)
