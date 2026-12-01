#!/usr/bin/env python3
from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import shutil
import sys
from datetime import datetime, timezone
from pathlib import Path, PurePosixPath

ALLOWED_ROOTS = ("README.md", "npe-cloud", "npe")
ALLOWED_SUFFIXES = {
    ".md", ".txt", ".json", ".jsonl", ".yaml", ".yml", ".toml",
    ".py", ".sh", ".js", ".jsx", ".ts", ".tsx", ".html", ".css",
    ".sql", ".xml", ".ini", ".cfg", ".lock",
}
ALLOWED_NAMES = {".gitignore", "Dockerfile", "Makefile", "LICENSE"}
SKIP_DIRS = {
    ".git", ".venv", "venv", "node_modules", "__pycache__", ".cache",
    "cache", "datasets", "data", "checkpoints", "runs", "logs",
    "artifacts", "dist", "build",
}
SECRET_NAME = re.compile(
    r"(^|[/_.-])(?:\.env(?:$|[._-])|id_rsa|id_ed25519|credentials?|secrets?|"
    r"tokens?|private[-_]?key|passwords?|service[-_]?accounts?)(?:[/_.-]|$)",
    re.IGNORECASE,
)
SECRET_CONTENT = [
    re.compile(rb"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----"),
    re.compile(rb"\bgh[pousr]_[A-Za-z0-9]{20,}\b"),
    re.compile(rb"\bAKIA[0-9A-Z]{16}\b"),
    re.compile(rb"""(?i)\b(?:api[_-]?key|access[_-]?token|client[_-]?secret|password)\b\s*[:=]\s*['"][^'"]{12,}['"]"""),
]
MAX_FILE_BYTES = 2 * 1024 * 1024
MAX_TOTAL_BYTES = 50 * 1024 * 1024


def utc_now() -> str:
    return datetime.now(timezone.utc).replace(microsecond=0).isoformat().replace("+00:00", "Z")


def git_blob_sha1(data: bytes) -> str:
    header = b"blob " + str(len(data)).encode("ascii") + b"\0"
    return hashlib.sha1(header + data).hexdigest()


def safe_relative(value: str) -> PurePosixPath:
    if "\\" in value or "\0" in value:
        raise ValueError(f"unsafe path: {value}")
    path = PurePosixPath(value)
    if path.is_absolute() or not path.parts or any(part in ("", ".", "..") for part in path.parts):
        raise ValueError(f"unsafe relative path: {value}")
    return path


def atomic_json(path: Path, payload: dict) -> None:
    temporary = path.with_name(path.name + ".tmp")
    temporary.write_text(json.dumps(payload, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    os.replace(temporary, path)


def load_index(vault_root: Path) -> dict:
    index_path = vault_root / "npe-backups/registry/index.json"
    if not index_path.is_file():
        raise ValueError("backup registry index is missing")
    try:
        index = json.loads(index_path.read_text(encoding="utf-8"))
    except json.JSONDecodeError as exc:
        raise ValueError(f"backup registry index is invalid: {exc}") from exc
    if index.get("branch") != "npe/backup-vault":
        raise ValueError("registry branch does not match npe/backup-vault")
    index.setdefault("snapshots", [])
    index.setdefault("external_artifacts", [])
    return index


def select_candidates(source_root: Path, omitted: dict) -> list[Path]:
    candidates = []
    for root_name in ALLOWED_ROOTS:
        root = source_root / root_name
        if not root.exists():
            continue
        if root.is_symlink():
            omitted["symlink-root"] = omitted.get("symlink-root", 0) + 1
            continue
        if root.is_file():
            candidates.append(root)
            continue
        for current, dirs, names in os.walk(root, topdown=True, followlinks=False):
            current_path = Path(current)
            kept = []
            for name in sorted(dirs):
                child = current_path / name
                if child.is_symlink():
                    omitted["symlink-directory"] = omitted.get("symlink-directory", 0) + 1
                elif name in SKIP_DIRS:
                    omitted["excluded-directory"] = omitted.get("excluded-directory", 0) + 1
                else:
                    kept.append(name)
            dirs[:] = kept
            for name in sorted(names):
                candidates.append(current_path / name)
    return sorted(candidates)


def build_snapshot(source_root: Path, vault_root: Path, source_ref: str, source_commit: str, output_file: Path | None = None) -> dict:
    source_root = source_root.resolve(strict=True)
    vault_root = vault_root.resolve(strict=True)
    if not source_root.is_dir() or not vault_root.is_dir():
        raise ValueError("source-root and vault-root must be existing directories")
    if not re.fullmatch(r"[a-f0-9]{40}", source_commit):
        raise ValueError("source-commit must be a full 40-character Git commit SHA")
    if not source_ref or "\n" in source_ref or "\r" in source_ref:
        raise ValueError("source-ref is required and must be a single line")

    index = load_index(vault_root)
    for entry in index.get("snapshots", []):
        if entry.get("source", {}).get("commit") == source_commit:
            result = {"status": "skipped_duplicate", "snapshot_id": "SKIPPED", "source_commit": source_commit}
            if output_file:
                with output_file.open("a", encoding="utf-8") as stream:
                    stream.write("snapshot_id=SKIPPED\n")
            return result

    omitted = {}
    candidates = select_candidates(source_root, omitted)
    timestamp = datetime.now(timezone.utc).strftime("%Y%m%dT%H%M%SZ")
    backup_id = f"source-{timestamp}-{source_commit[:12]}"
    snapshot_dir = vault_root / "npe-backups/snapshots" / backup_id
    if snapshot_dir.exists():
        raise FileExistsError(f"snapshot directory already exists: {backup_id}")
    files_root = snapshot_dir / "files"
    files_root.mkdir(parents=True, exist_ok=False)

    artifacts = []
    total_bytes = 0
    try:
        for source_path in candidates:
            relative_path = source_path.relative_to(source_root).as_posix()
            safe_relative(relative_path)
            if source_path.is_symlink():
                omitted["symlink-file"] = omitted.get("symlink-file", 0) + 1
                continue
            if not source_path.is_file():
                omitted["non-regular-file"] = omitted.get("non-regular-file", 0) + 1
                continue
            if SECRET_NAME.search(relative_path):
                omitted["sensitive-filename"] = omitted.get("sensitive-filename", 0) + 1
                continue
            if source_path.name not in ALLOWED_NAMES and source_path.suffix.lower() not in ALLOWED_SUFFIXES:
                omitted["non-text-or-unapproved-extension"] = omitted.get("non-text-or-unapproved-extension", 0) + 1
                continue
            size = source_path.stat().st_size
            if size > MAX_FILE_BYTES:
                omitted["file-over-2-MiB"] = omitted.get("file-over-2-MiB", 0) + 1
                continue
            data = source_path.read_bytes()
            if any(pattern.search(data) for pattern in SECRET_CONTENT):
                omitted["suspected-secret-content"] = omitted.get("suspected-secret-content", 0) + 1
                continue
            if total_bytes + len(data) > MAX_TOTAL_BYTES:
                omitted["snapshot-over-50-MiB"] = omitted.get("snapshot-over-50-MiB", 0) + 1
                continue

            target = files_root / Path(*safe_relative(relative_path).parts)
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(data)
            artifacts.append({
                "path": relative_path,
                "size_bytes": len(data),
                "git_blob_sha1": git_blob_sha1(data),
                "sha256": hashlib.sha256(data).hexdigest(),
                "storage": "github_branch",
            })
            total_bytes += len(data)

        if not artifacts:
            raise ValueError("no eligible NPE source files found; refusing empty snapshot")

        for item in artifacts:
            target = files_root / Path(*safe_relative(item["path"]).parts)
            data = target.read_bytes()
            if len(data) != item["size_bytes"]:
                raise ValueError(f"snapshot read-back size mismatch: {item['path']}")
            if hashlib.sha256(data).hexdigest() != item["sha256"]:
                raise ValueError(f"snapshot read-back SHA-256 mismatch: {item['path']}")
            if git_blob_sha1(data) != item["git_blob_sha1"]:
                raise ValueError(f"snapshot read-back Git blob SHA-1 mismatch: {item['path']}")

        manifest = {
            "schema_version": 1,
            "backup_id": backup_id,
            "created_at_utc": utc_now(),
            "kind": "source_snapshot",
            "source": {
                "repository": "japaguimarassi-create/J",
                "branch": source_ref,
                "commit": source_commit,
            },
            "artifacts": artifacts,
            "verification": {
                "status": "verified",
                "method": "Every copied file was read back and checked by size, SHA-256 and Git blob SHA-1.",
            },
            "omitted_summary": omitted,
        }
        atomic_json(snapshot_dir / "manifest.json", manifest)

        index.setdefault("snapshots", []).append({
            "backup_id": backup_id,
            "kind": "source_snapshot",
            "status": "stored_in_github_branch",
            "manifest": f"npe-backups/snapshots/{backup_id}/manifest.json",
            "description": "Filtered NPE source/configuration snapshot; secrets, binary and oversized files omitted.",
            "source": {
                "repository": "japaguimarassi-create/J",
                "branch": source_ref,
                "commit": source_commit,
            },
            "artifact_count": len(artifacts),
            "total_bytes": total_bytes,
            "omitted_counts": omitted,
            "includes_model_weights": False,
            "includes_datasets": False,
        })
        index["updated_at_utc"] = datetime.now(timezone.utc).date().isoformat()
        atomic_json(vault_root / "npe-backups/registry/index.json", index)
    except Exception:
        shutil.rmtree(snapshot_dir, ignore_errors=True)
        raise

    if output_file:
        with output_file.open("a", encoding="utf-8") as stream:
            stream.write(f"snapshot_id={backup_id}\n")
    return {
        "status": "created",
        "snapshot_id": backup_id,
        "artifact_count": len(artifacts),
        "total_bytes": total_bytes,
        "omitted_counts": omitted,
    }


def verify_snapshot(vault_root: Path, backup_id: str) -> dict:
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]{2,79}", backup_id):
        raise ValueError("invalid backup_id")
    vault_root = vault_root.resolve(strict=True)
    snapshot_dir = vault_root / "npe-backups/snapshots" / backup_id
    manifest_path = snapshot_dir / "manifest.json"
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    if manifest.get("backup_id") != backup_id or manifest.get("kind") != "source_snapshot":
        raise ValueError("snapshot manifest identity or kind mismatch")
    checked = 0
    expected = set()
    for item in manifest.get("artifacts", []):
        relative = safe_relative(str(item.get("path", ""))).as_posix()
        if relative in expected:
            raise ValueError(f"duplicate manifest path: {relative}")
        expected.add(relative)
        path = snapshot_dir / "files" / Path(*PurePosixPath(relative).parts)
        if path.is_symlink() or not path.is_file():
            raise ValueError(f"missing or unsafe snapshot file: {relative}")
        data = path.read_bytes()
        if len(data) != item.get("size_bytes"):
            raise ValueError(f"snapshot size mismatch: {relative}")
        if hashlib.sha256(data).hexdigest() != item.get("sha256"):
            raise ValueError(f"snapshot SHA-256 mismatch: {relative}")
        if git_blob_sha1(data) != item.get("git_blob_sha1"):
            raise ValueError(f"snapshot Git blob SHA-1 mismatch: {relative}")
        checked += 1
    files_root = snapshot_dir / "files"
    actual = set()
    for path in files_root.rglob("*"):
        if path.is_symlink():
            raise ValueError(f"snapshot contains a symlink: {path.relative_to(files_root)}")
        if path.is_file():
            actual.add(path.relative_to(files_root).as_posix())
    if actual != expected:
        missing = sorted(expected - actual)
        extra = sorted(actual - expected)
        raise ValueError(f"snapshot inventory mismatch; missing={missing[:10]}, extra={extra[:10]}")
    return {"status": "verified", "backup_id": backup_id, "files_checked": checked}


def main() -> int:
    parser = argparse.ArgumentParser(description="Create and verify filtered NPE source snapshots")
    sub = parser.add_subparsers(dest="command", required=True)

    create = sub.add_parser("create")
    create.add_argument("--source-root", required=True)
    create.add_argument("--vault-root", required=True)
    create.add_argument("--source-ref", required=True)
    create.add_argument("--source-commit", required=True)
    create.add_argument("--github-output")
    create.set_defaults(func=lambda args: print(json.dumps(build_snapshot(
        Path(args.source_root), Path(args.vault_root), args.source_ref, args.source_commit,
        Path(args.github_output) if args.github_output else None
    ), indent=2)))

    verify = sub.add_parser("verify")
    verify.add_argument("--vault-root", required=True)
    verify.add_argument("--snapshot-id", required=True)
    verify.set_defaults(func=lambda args: print(json.dumps(verify_snapshot(
        Path(args.vault_root), args.snapshot_id
    ), indent=2)))

    args = parser.parse_args()
    try:
        args.func(args)
        return 0
    except (OSError, ValueError, json.JSONDecodeError, FileExistsError) as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
