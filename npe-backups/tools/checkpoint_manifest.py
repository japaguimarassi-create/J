#!/usr/bin/env python3
from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import stat
import sys
from datetime import datetime, timezone
from pathlib import Path, PurePosixPath
from urllib.parse import urlsplit

SCHEMA_VERSION = 1
SECRET_PATH = re.compile(
    r"(^|[/_.-])(?:\.env(?:$|[._-])|id_rsa|id_ed25519|credentials?|secrets?|private[-_]?key|passwords?)(?:[/_.-]|$)",
    re.IGNORECASE,
)
SECRET_CONTENT = [
    re.compile(rb"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----"),
    re.compile(rb"\bgh[pousr]_[A-Za-z0-9]{20,}\b"),
    re.compile(rb"\bAKIA[0-9A-Z]{16}\b"),
    re.compile(rb"""(?i)\b(?:api[_-]?key|access[_-]?token|client[_-]?secret|password)\b\s*[:=]\s*['"][^'"]{16,}['"]"""),
]
TEXT_SUFFIXES = {".json", ".yaml", ".yml", ".toml", ".txt", ".md", ".ini", ".cfg"}
SKIP_DIRS = {".git", "__pycache__", ".cache", "tmp", "temp"}
VARIANTS = {"conversation", "programming", "reasoning", "unified"}


def now_utc() -> str:
    return datetime.now(timezone.utc).replace(microsecond=0).isoformat().replace("+00:00", "Z")


def safe_relative(value: str) -> PurePosixPath:
    if "\\" in value or "\0" in value:
        raise ValueError(f"unsafe path: {value}")
    path = PurePosixPath(value)
    if path.is_absolute() or not path.parts or any(part in ("", ".", "..") for part in path.parts):
        raise ValueError(f"unsafe relative path: {value}")
    return path


def safe_storage_uri(value: str) -> str:
    parsed = urlsplit(value)
    if parsed.scheme not in {"oci", "s3", "r2"}:
        raise ValueError("storage URI must use oci://, s3:// or r2://")
    if not parsed.netloc or parsed.username or parsed.password or "@" in parsed.netloc:
        raise ValueError("storage URI must not contain credentials")
    if parsed.query or parsed.fragment:
        raise ValueError("storage URI must not contain query strings or fragments")
    if not parsed.path or any(part in (".", "..") for part in PurePosixPath(parsed.path).parts):
        raise ValueError("storage URI must identify a bucket and safe object prefix")
    return value.rstrip("/")


def sha256_file(path: Path) -> tuple[str, int]:
    digest = hashlib.sha256()
    size = 0
    with path.open("rb") as stream:
        while chunk := stream.read(8 * 1024 * 1024):
            digest.update(chunk)
            size += len(chunk)
    return digest.hexdigest(), size


def scan_checkpoint(root: Path, prefix: str, backup_id: str) -> list[dict]:
    artifacts = []
    for current, dirs, names in os.walk(root, topdown=True, followlinks=False):
        parent = Path(current)
        kept = []
        for name in sorted(dirs):
            child = parent / name
            if child.is_symlink():
                raise ValueError(f"symlink directory rejected: {child.relative_to(root)}")
            if name not in SKIP_DIRS:
                kept.append(name)
        dirs[:] = kept
        for name in sorted(names):
            path = parent / name
            relative = path.relative_to(root).as_posix()
            safe_relative(relative)
            if path.is_symlink():
                raise ValueError(f"symlink file rejected: {relative}")
            if SECRET_PATH.search(relative):
                raise ValueError(f"sensitive filename rejected: {relative}")
            if not stat.S_ISREG(path.stat().st_mode):
                raise ValueError(f"non-regular file rejected: {relative}")
            if path.suffix.lower() in TEXT_SUFFIXES and path.stat().st_size <= 1024 * 1024:
                data = path.read_bytes()
                if any(pattern.search(data) for pattern in SECRET_CONTENT):
                    raise ValueError(f"possible secret content rejected: {relative}")
            digest, size = sha256_file(path)
            role = "model_or_tokenizer_file"
            if path.suffix.lower() in {".safetensors", ".gguf", ".bin", ".pt", ".pth"}:
                role = "model_or_training_weights"
            artifacts.append({
                "path": relative,
                "size_bytes": size,
                "sha256": digest,
                "storage": "external_object_storage",
                "storage_uri": f"{prefix}/{backup_id}/{relative}",
                "role": role,
            })
    if not artifacts:
        raise ValueError("checkpoint directory contains no regular files")
    return artifacts


def validate_manifest(manifest: dict) -> None:
    if manifest.get("schema_version") != SCHEMA_VERSION:
        raise ValueError("unsupported manifest schema version")
    backup_id = str(manifest.get("backup_id", ""))
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]{2,79}", backup_id):
        raise ValueError("invalid backup_id")
    if manifest.get("kind") != "external_artifact":
        raise ValueError("manifest kind must be external_artifact")
    checkpoint = manifest.get("checkpoint", {})
    if checkpoint.get("variant") not in VARIANTS:
        raise ValueError("invalid checkpoint variant")
    if not isinstance(checkpoint.get("generation"), int) or checkpoint["generation"] < 0:
        raise ValueError("generation must be a non-negative integer")
    if not isinstance(manifest.get("source"), dict) or not manifest["source"].get("repository"):
        raise ValueError("source.repository is required")
    storage = manifest.get("storage", {})
    safe_storage_uri(str(storage.get("object_prefix", "")))
    if storage.get("upload_status") not in {"pending", "uploaded", "verified", "failed"}:
        raise ValueError("invalid upload_status")
    if not isinstance(manifest.get("artifacts"), list) or not manifest["artifacts"]:
        raise ValueError("artifacts must be a non-empty list")
    seen = set()
    for item in manifest["artifacts"]:
        relative = safe_relative(str(item.get("path", ""))).as_posix()
        if relative in seen:
            raise ValueError(f"duplicate artifact: {relative}")
        seen.add(relative)
        if not isinstance(item.get("size_bytes"), int) or item["size_bytes"] < 0:
            raise ValueError(f"invalid size: {relative}")
        if not re.fullmatch(r"[a-f0-9]{64}", str(item.get("sha256", ""))):
            raise ValueError(f"invalid SHA-256: {relative}")
        if item.get("storage") != "external_object_storage":
            raise ValueError(f"invalid storage type: {relative}")
        safe_storage_uri(str(item.get("storage_uri", "")))


def load_manifest(path: Path) -> dict:
    try:
        manifest = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        raise ValueError(f"cannot read manifest: {exc}") from exc
    validate_manifest(manifest)
    return manifest


def command_create(args: argparse.Namespace) -> None:
    root = Path(args.checkpoint_dir).resolve(strict=True)
    if not root.is_dir():
        raise ValueError("checkpoint-dir must be a directory")
    output = Path(args.output).resolve()
    if output == root or root in output.parents:
        raise ValueError("manifest output must be outside checkpoint-dir")
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]{2,79}", args.backup_id):
        raise ValueError("backup_id must contain 3-80 safe characters")
    prefix = safe_storage_uri(args.storage_uri)
    artifacts = scan_checkpoint(root, prefix, args.backup_id)
    manifest = {
        "schema_version": SCHEMA_VERSION,
        "backup_id": args.backup_id,
        "created_at_utc": now_utc(),
        "kind": "external_artifact",
        "source": {
            "repository": args.source_repository,
            "branch": args.source_branch,
            "commit": args.source_commit,
        },
        "checkpoint": {
            "variant": args.variant,
            "generation": args.generation,
            "base_model": args.base_model,
            "base_model_revision": args.base_model_revision,
            "tokenizer": args.tokenizer,
            "tokenizer_revision": args.tokenizer_revision,
        },
        "training": {
            "run_id": args.run_id,
            "config_sha256": sha256_file(Path(args.training_config).resolve(strict=True))[0] if args.training_config else "",
        },
        "evaluation": {
            "report_sha256": sha256_file(Path(args.evaluation_report).resolve(strict=True))[0] if args.evaluation_report else "",
        },
        "storage": {
            "provider": prefix.split(":", 1)[0],
            "object_prefix": prefix,
            "upload_status": "pending",
            "remote_readback_verified": False,
        },
        "artifacts": artifacts,
        "verification": {
            "status": "local_files_hashed",
            "method": "Streaming SHA-256 and byte-size verification for each regular file.",
        },
    }
    validate_manifest(manifest)
    output.parent.mkdir(parents=True, exist_ok=True)
    temporary = output.with_name(output.name + ".tmp")
    temporary.write_text(json.dumps(manifest, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    os.replace(temporary, output)
    print(json.dumps({
        "status": "manifest_created",
        "backup_id": args.backup_id,
        "artifact_count": len(artifacts),
        "total_bytes": sum(item["size_bytes"] for item in artifacts),
        "remote_upload_performed": False,
        "manifest": str(output),
    }, indent=2))


def command_verify(args: argparse.Namespace) -> None:
    manifest = load_manifest(Path(args.manifest).resolve(strict=True))
    root = Path(args.checkpoint_dir).resolve(strict=True)
    checked = 0
    for item in manifest["artifacts"]:
        relative = safe_relative(item["path"])
        path = root.joinpath(*relative.parts)
        if path.is_symlink() or not path.is_file():
            raise ValueError(f"checkpoint file missing or unsafe: {relative}")
        digest, size = sha256_file(path)
        if size != item["size_bytes"]:
            raise ValueError(f"size mismatch: {relative}")
        if digest != item["sha256"]:
            raise ValueError(f"SHA-256 mismatch: {relative}")
        checked += 1
    print(json.dumps({
        "status": "local_checkpoint_verified",
        "backup_id": manifest["backup_id"],
        "files_checked": checked,
    }, indent=2))


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description="Create and verify NPE external checkpoint manifests")
    sub = parser.add_subparsers(dest="command", required=True)
    create = sub.add_parser("create")
    create.add_argument("--checkpoint-dir", required=True)
    create.add_argument("--output", required=True)
    create.add_argument("--backup-id", required=True)
    create.add_argument("--storage-uri", required=True)
    create.add_argument("--variant", required=True, choices=sorted(VARIANTS))
    create.add_argument("--generation", required=True, type=int)
    create.add_argument("--base-model", required=True)
    create.add_argument("--base-model-revision", default="")
    create.add_argument("--tokenizer", required=True)
    create.add_argument("--tokenizer-revision", default="")
    create.add_argument("--run-id", default="")
    create.add_argument("--training-config")
    create.add_argument("--evaluation-report")
    create.add_argument("--source-repository", default="japaguimarassi-create/J")
    create.add_argument("--source-branch", default="")
    create.add_argument("--source-commit", default="")
    create.set_defaults(func=command_create)

    verify = sub.add_parser("verify")
    verify.add_argument("--manifest", required=True)
    verify.add_argument("--checkpoint-dir", required=True)
    verify.set_defaults(func=command_verify)
    return parser


def main() -> int:
    args = build_parser().parse_args()
    try:
        args.func(args)
        return 0
    except (OSError, ValueError, json.JSONDecodeError) as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
