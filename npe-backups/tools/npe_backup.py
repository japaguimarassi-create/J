#!/usr/bin/env python3
from __future__ import annotations

import argparse
import hashlib
import io
import json
import os
import re
import shutil
import sys
import tarfile
import tempfile
from datetime import datetime, timezone
from pathlib import Path, PurePosixPath

SCHEMA_VERSION = 1
MAX_FILE_BYTES = 5 * 1024 * 1024
MAX_ARCHIVE_BYTES = 25 * 1024 * 1024
ALLOWED_SUFFIXES = {
    ".md", ".txt", ".json", ".yaml", ".yml", ".toml", ".py", ".sh",
    ".js", ".jsx", ".ts", ".tsx", ".html", ".css", ".sql", ".xml",
    ".ini", ".cfg", ".lock", ".csv"
}
ALLOWED_NAMES = {".gitignore", "Dockerfile", "Makefile", "LICENSE"}
SKIP_DIRS = {
    ".git", ".venv", "venv", "node_modules", "__pycache__", ".cache",
    "cache", "datasets", "checkpoints", "runs", "logs", "artifacts",
    "dist", "build"
}
SECRET_NAME = re.compile(
    r"(^|[/_.-])(.env($|[._-])|id_rsa|id_ed25519|credentials?|secrets?|"
    r"private[-_]?key|passwords?)([/_.-]|$)",
    re.IGNORECASE
)
SECRET_CONTENT = [
    re.compile(rb"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----"),
    re.compile(rb"\bgh[pousr]_[A-Za-z0-9]{20,}\b"),
    re.compile(rb"\bAKIA[0-9A-Z]{16}\b"),
    re.compile(rb"(?i)\b(?:api[_-]?key|access[_-]?token|client[_-]?secret|password)\b\s*[:=]\s*['\"][^'\"]{12,}['\"]"),
]


def utc_now() -> str:
    return datetime.now(timezone.utc).replace(microsecond=0).isoformat().replace("+00:00", "Z")


def sha256_bytes(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def git_blob_sha1(data: bytes) -> str:
    header = b"blob " + str(len(data)).encode("ascii") + b"\0"
    return hashlib.sha1(header + data).hexdigest()


def safe_relative_path(value: str) -> PurePosixPath:
    path = PurePosixPath(value)
    if path.is_absolute() or not path.parts or any(part in ("", ".", "..") for part in path.parts):
        raise ValueError(f"unsafe relative path: {value}")
    if "\\" in value or "\0" in value:
        raise ValueError(f"unsafe path characters: {value}")
    return path


def is_text_candidate(path: Path) -> bool:
    return path.name in ALLOWED_NAMES or path.suffix.lower() in ALLOWED_SUFFIXES


def collect_files(source: Path) -> tuple[list[tuple[str, bytes]], list[dict[str, str]]]:
    included: list[tuple[str, bytes]] = []
    omitted: list[dict[str, str]] = []
    total = 0

    for current, dirs, names in os.walk(source, topdown=True, followlinks=False):
        current_path = Path(current)
        dirs[:] = [
            name for name in dirs
            if name not in SKIP_DIRS and not (current_path / name).is_symlink()
        ]

        for name in sorted(names):
            path = current_path / name
            relative = path.relative_to(source).as_posix()

            if path.is_symlink():
                omitted.append({"path": relative, "reason": "symlink"})
                continue
            if SECRET_NAME.search(relative):
                omitted.append({"path": relative, "reason": "sensitive-name"})
                continue
            if not is_text_candidate(path):
                omitted.append({"path": relative, "reason": "non-text-or-unapproved-extension"})
                continue

            size = path.stat().st_size
            if size > MAX_FILE_BYTES:
                omitted.append({"path": relative, "reason": "larger-than-5-MiB-use-object-storage"})
                continue

            data = path.read_bytes()
            if any(pattern.search(data) for pattern in SECRET_CONTENT):
                omitted.append({"path": relative, "reason": "suspected-secret-content"})
                continue

            total += len(data)
            if total > MAX_ARCHIVE_BYTES:
                raise ValueError("selected text files exceed the 25 MiB source bundle limit")

            included.append((relative, data))

    if not included:
        raise ValueError("no eligible text files found in source directory")

    return included, omitted


def write_json(path: Path, payload: dict) -> None:
    temporary = path.with_name(path.name + ".tmp")
    temporary.write_text(json.dumps(payload, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    os.replace(temporary, path)


def load_manifest(path: Path) -> dict:
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        raise ValueError(f"cannot read manifest: {exc}") from exc

    if data.get("schema_version") != SCHEMA_VERSION:
        raise ValueError("unsupported manifest schema_version")
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]{2,79}", str(data.get("backup_id", ""))):
        raise ValueError("invalid backup_id")
    if data.get("kind") != "archive_bundle":
        raise ValueError("manifest kind must be archive_bundle")
    if not isinstance(data.get("artifacts"), list) or not data["artifacts"]:
        raise ValueError("manifest artifacts must be a non-empty list")
    return data


def verify_bundle(manifest_path: Path) -> dict:
    manifest = load_manifest(manifest_path)
    archive_info = manifest.get("archive", {})
    archive_name = archive_info.get("file", "")
    if not archive_name or Path(archive_name).name != archive_name:
        raise ValueError("manifest archive filename is unsafe")

    archive_path = manifest_path.parent / archive_name
    if not archive_path.is_file() or archive_path.is_symlink():
        raise ValueError("archive file is missing or unsafe")

    archive_size = archive_path.stat().st_size
    if archive_size > MAX_ARCHIVE_BYTES:
        raise ValueError("archive exceeds the 25 MiB safety limit")
    archive_bytes = archive_path.read_bytes()
    if len(archive_bytes) != archive_info.get("size_bytes"):
        raise ValueError("archive size does not match manifest")
    if sha256_bytes(archive_bytes) != archive_info.get("sha256"):
        raise ValueError("archive SHA-256 mismatch")

    expected = {}
    for item in manifest["artifacts"]:
        rel = safe_relative_path(str(item.get("path", ""))).as_posix()
        if rel in expected:
            raise ValueError(f"duplicate manifest path: {rel}")
        expected[rel] = item

    actual = set()
    total_verified = 0
    with tarfile.open(archive_path, "r:gz") as bundle:
        for member in bundle.getmembers():
            rel = safe_relative_path(member.name).as_posix()
            if rel in actual:
                raise ValueError(f"duplicate archive path: {rel}")
            if not member.isfile():
                raise ValueError(f"non-regular archive member rejected: {rel}")
            if rel not in expected:
                raise ValueError(f"unexpected archive member: {rel}")
            item = expected[rel]
            expected_size = item.get("size_bytes")
            if not isinstance(expected_size, int) or expected_size < 0 or expected_size > MAX_FILE_BYTES:
                raise ValueError(f"manifest file size exceeds safety limit: {rel}")
            if member.size != expected_size:
                raise ValueError(f"archive header size mismatch: {rel}")
            stream = bundle.extractfile(member)
            if stream is None:
                raise ValueError(f"cannot read archive member: {rel}")
            digest = hashlib.sha256()
            byte_count = 0
            while True:
                chunk = stream.read(1024 * 1024)
                if not chunk:
                    break
                byte_count += len(chunk)
                if byte_count > MAX_FILE_BYTES:
                    raise ValueError(f"archive member exceeds safety limit: {rel}")
                digest.update(chunk)
            if byte_count != expected_size:
                raise ValueError(f"file size mismatch: {rel}")
            if digest.hexdigest() != item.get("sha256"):
                raise ValueError(f"file SHA-256 mismatch: {rel}")
            total_verified += byte_count
            if total_verified > MAX_ARCHIVE_BYTES:
                raise ValueError("uncompressed files exceed the 25 MiB safety limit")
            actual.add(rel)

    if actual != set(expected):
        missing = sorted(set(expected) - actual)
        raise ValueError(f"archive is missing files: {missing}")

    return {
        "status": "verified",
        "backup_id": manifest["backup_id"],
        "file_count": len(actual),
        "archive": str(archive_path),
        "archive_sha256": archive_info["sha256"]
    }


def command_pack(args: argparse.Namespace) -> None:
    source = Path(args.source).resolve(strict=True)
    output = Path(args.output).resolve()
    if not source.is_dir():
        raise ValueError("source must be a directory")
    if output == source or source in output.parents:
        raise ValueError("output directory must not be inside the source directory")
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]{2,79}", args.backup_id):
        raise ValueError("backup_id must be 3-80 safe characters")

    output.mkdir(parents=True, exist_ok=True)
    files, omitted = collect_files(source)
    archive_name = args.backup_id + ".tar.gz"
    archive_path = output / archive_name
    manifest_path = output / (args.backup_id + ".manifest.json")
    temporary = output / (archive_name + ".tmp")

    artifacts = []
    with tarfile.open(temporary, "w:gz", compresslevel=6) as bundle:
        for relative, data in files:
            info = tarfile.TarInfo(relative)
            info.size = len(data)
            info.mode = 0o644
            info.mtime = 0
            bundle.addfile(info, io.BytesIO(data))
            artifacts.append({
                "path": relative,
                "size_bytes": len(data),
                "sha256": sha256_bytes(data),
                "storage": "local_archive"
            })

    if temporary.stat().st_size > MAX_ARCHIVE_BYTES:
        temporary.unlink(missing_ok=True)
        raise ValueError("compressed archive exceeds the 25 MiB limit")

    os.replace(temporary, archive_path)
    archive_bytes = archive_path.read_bytes()
    manifest = {
        "schema_version": SCHEMA_VERSION,
        "backup_id": args.backup_id,
        "created_at_utc": utc_now(),
        "kind": "archive_bundle",
        "source": {
            "repository": "local-filesystem",
            "branch": "",
            "commit": ""
        },
        "artifacts": artifacts,
        "archive": {
            "file": archive_name,
            "size_bytes": len(archive_bytes),
            "sha256": sha256_bytes(archive_bytes)
        },
        "omitted": omitted,
        "verification": {
            "status": "not_verified",
            "method": "SHA-256 for archive and every regular file member"
        }
    }
    write_json(manifest_path, manifest)
    result = verify_bundle(manifest_path)
    manifest["verification"]["status"] = "verified"
    manifest["verification"]["verified_at_utc"] = utc_now()
    write_json(manifest_path, manifest)

    sidecar = output / (archive_name + ".sha256")
    sidecar.write_text(manifest["archive"]["sha256"] + "  " + archive_name + "\n", encoding="ascii")
    print(json.dumps({
        **result,
        "manifest": str(manifest_path),
        "omitted_count": len(omitted),
        "omitted_paths": omitted
    }, indent=2))


def command_verify(args: argparse.Namespace) -> None:
    print(json.dumps(verify_bundle(Path(args.manifest).resolve(strict=True)), indent=2))


def command_restore(args: argparse.Namespace) -> None:
    manifest_path = Path(args.manifest).resolve(strict=True)
    verify_bundle(manifest_path)
    manifest = load_manifest(manifest_path)
    archive_path = manifest_path.parent / manifest["archive"]["file"]
    destination = Path(args.destination).resolve()
    destination.mkdir(parents=True, exist_ok=True)
    root = destination.resolve()

    with tarfile.open(archive_path, "r:gz") as bundle:
        members = bundle.getmembers()
        planned = []
        for member in members:
            rel = safe_relative_path(member.name)
            if not member.isfile():
                raise ValueError(f"refusing non-regular archive member: {member.name}")
            target = root.joinpath(*rel.parts)
            resolved = target.resolve()
            if root != resolved and root not in resolved.parents:
                raise ValueError(f"restore path escapes destination: {member.name}")
            if target.exists() and not args.overwrite:
                raise FileExistsError(f"target already exists: {target}")
            cursor = root
            for part in rel.parts[:-1]:
                cursor = cursor / part
                if cursor.is_symlink():
                    raise ValueError(f"refusing symlink parent: {cursor}")
            if target.is_symlink():
                raise ValueError(f"refusing to overwrite symlink: {target}")
            planned.append((member, target))

        for member, target in planned:
            target.parent.mkdir(parents=True, exist_ok=True)
            stream = bundle.extractfile(member)
            if stream is None:
                raise ValueError(f"cannot read archive member: {member.name}")
            temporary_path = None
            try:
                with tempfile.NamedTemporaryFile(
                    mode="wb",
                    prefix=target.name + ".npe-",
                    suffix=".tmp",
                    dir=target.parent,
                    delete=False
                ) as output:
                    temporary_path = Path(output.name)
                    shutil.copyfileobj(stream, output)
                os.replace(temporary_path, target)
                target.chmod(0o644)
            finally:
                if temporary_path is not None:
                    temporary_path.unlink(missing_ok=True)

    print(json.dumps({
        "status": "restored",
        "backup_id": manifest["backup_id"],
        "destination": str(root),
        "file_count": len(manifest["artifacts"])
    }, indent=2))


def command_verify_git(args: argparse.Namespace) -> None:
    manifest_path = Path(args.manifest).resolve(strict=True)
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    root = Path(args.repo_root).resolve(strict=True)
    checked = 0

    for item in manifest.get("artifacts", []):
        rel = safe_relative_path(str(item["path"]))
        path = root.joinpath(*rel.parts)
        if not path.is_file() or path.is_symlink():
            raise ValueError(f"snapshot file missing or unsafe: {rel}")
        data = path.read_bytes()
        expected = item.get("git_blob_sha1")
        actual = git_blob_sha1(data)
        if not expected or actual != expected:
            raise ValueError(f"Git blob SHA-1 mismatch: {rel}")
        if len(data) != item.get("size_bytes"):
            raise ValueError(f"snapshot size mismatch: {rel}")
        checked += 1

    print(json.dumps({
        "status": "verified",
        "backup_id": manifest.get("backup_id"),
        "files_checked": checked
    }, indent=2))


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description="NPE local backup, verification and restore utility")
    sub = parser.add_subparsers(dest="command", required=True)

    pack = sub.add_parser("pack", help="Create a small, safe text-source backup bundle")
    pack.add_argument("--source", required=True)
    pack.add_argument("--output", required=True)
    pack.add_argument("--backup-id", required=True)
    pack.set_defaults(func=command_pack)

    verify = sub.add_parser("verify", help="Verify archive and per-file SHA-256 hashes")
    verify.add_argument("--manifest", required=True)
    verify.set_defaults(func=command_verify)

    restore = sub.add_parser("restore", help="Verify then restore files without path traversal")
    restore.add_argument("--manifest", required=True)
    restore.add_argument("--destination", required=True)
    restore.add_argument("--overwrite", action="store_true")
    restore.set_defaults(func=command_restore)

    verify_git = sub.add_parser("verify-git", help="Verify a GitHub source snapshot against Git blob SHA-1")
    verify_git.add_argument("--manifest", required=True)
    verify_git.add_argument("--repo-root", required=True)
    verify_git.set_defaults(func=command_verify_git)

    return parser


def main() -> int:
    parser = build_parser()
    args = parser.parse_args()
    try:
        args.func(args)
        return 0
    except (OSError, ValueError, tarfile.TarError, FileExistsError) as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
