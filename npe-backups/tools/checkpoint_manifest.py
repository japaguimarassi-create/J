#!/usr/bin/env python3
from __future__ import annotations

import argparse
import hashlib
import json
import math
import os
import re
import stat
import sys
from datetime import datetime, timezone
from pathlib import Path, PurePosixPath
from urllib.parse import urlsplit

SCHEMA_VERSION = 1
SECRET_PATH = re.compile(
    r"(^|[/_.-])(?:\.env(?:$|[._-])|id_rsa|id_ed25519|credentials?|secrets?|tokens?|api[-_]?keys?|private[-_]?key|passwords?|service[-_]?accounts?)(?:[/_.-]|$)",
    re.IGNORECASE,
)
SECRET_CONTENT = [
    re.compile(rb"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----"),
    re.compile(rb"\bgh[pousr]_[A-Za-z0-9]{20,}\b"),
    re.compile(rb"\bAKIA[0-9A-Z]{16}\b"),
    re.compile(rb"""(?i)\b(?:api[_-]?key|access[_-]?token|client[_-]?secret|password)\b\s*[:=]\s*['"][^'"]{16,}['"]"""),
    re.compile(rb"""(?i)\bauthorization\b\s*[:=]\s*['"]?bearer\s+[A-Za-z0-9._~+/=-]{20,}"""),
    re.compile(rb"""(?i)\bbearer\s+[A-Za-z0-9._~+/=-]{24,}\b"""),
    re.compile(rb"""https?://[^/\s:@]+:[^@\s]+@"""),
]
TEXT_SUFFIXES = {
    ".json", ".jsonl", ".yaml", ".yml", ".toml", ".txt", ".md", ".ini", ".cfg",
    ".py", ".sh", ".js", ".jsx", ".ts", ".tsx", ".sql", ".xml", ".lock",
    ".conf", ".properties"
}
SKIP_DIRS = {".git", ".venv", "venv", "node_modules", "__pycache__", ".cache", "tmp", "temp", "datasets", "data", "runs", "logs", "artifacts", "training_logs"}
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
    parts = [part for part in parsed.path.split("/") if part]
    if len(parts) < 2 or any(part in (".", "..") for part in parts):
        raise ValueError("storage URI must identify a bucket and safe object prefix")
    return value.rstrip("/")


def parse_object_uri(value: str) -> tuple[str, str, str]:
    parsed = urlsplit(safe_storage_uri(value))
    parts = [part for part in parsed.path.split("/") if part]
    return parsed.netloc, parts[0], "/".join(parts[1:])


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
    if not isinstance(manifest, dict) or manifest.get("schema_version") != SCHEMA_VERSION:
        raise ValueError("unsupported manifest schema version")
    backup_id = str(manifest.get("backup_id", ""))
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]{2,79}", backup_id):
        raise ValueError("invalid backup_id")
    if manifest.get("kind") != "external_artifact":
        raise ValueError("manifest kind must be external_artifact")
    checkpoint = manifest.get("checkpoint")
    if not isinstance(checkpoint, dict) or checkpoint.get("variant") not in VARIANTS:
        raise ValueError("invalid checkpoint variant")
    generation = checkpoint.get("generation")
    if not isinstance(generation, int) or isinstance(generation, bool) or generation < 0:
        raise ValueError("generation must be a non-negative integer")
    for key in ("base_model", "tokenizer"):
        if not isinstance(checkpoint.get(key), str) or not checkpoint[key].strip():
            raise ValueError(f"checkpoint.{key} is required")
    source = manifest.get("source")
    if not isinstance(source, dict) or not isinstance(source.get("repository"), str) or not source["repository"]:
        raise ValueError("source.repository is required")
    storage = manifest.get("storage")
    if not isinstance(storage, dict):
        raise ValueError("storage metadata is required")
    prefix = safe_storage_uri(str(storage.get("object_prefix", "")))
    if storage.get("provider") != urlsplit(prefix).scheme:
        raise ValueError("storage provider does not match object_prefix")
    if storage.get("upload_status") not in {"pending", "uploaded", "verified", "failed"}:
        raise ValueError("invalid upload_status")
    if not isinstance(storage.get("remote_readback_verified"), bool):
        raise ValueError("remote_readback_verified must be boolean")
    prefix_object_name = parse_object_uri(prefix)[2]
    expected_prefix = f"{prefix_object_name}/{backup_id}/"
    lineage = manifest.get("lineage")
    if not isinstance(lineage, dict):
        raise ValueError("lineage metadata is required")
    parent_ids = lineage.get("parent_ids")
    if not isinstance(parent_ids, list) or any(not isinstance(value, str) or not value for value in parent_ids):
        raise ValueError("lineage.parent_ids must be a list of non-empty strings")
    if len(parent_ids) != len(set(parent_ids)):
        raise ValueError("lineage.parent_ids must be unique")
    selection_score = lineage.get("selection_score")
    if selection_score is not None and (
        not isinstance(selection_score, (int, float))
        or isinstance(selection_score, bool)
        or not math.isfinite(selection_score)
    ):
        raise ValueError("lineage.selection_score must be finite or null")
    if not isinstance(lineage.get("mutation_id"), str):
        raise ValueError("lineage.mutation_id must be a string")
    if not isinstance(manifest.get("artifacts"), list) or not manifest["artifacts"]:
        raise ValueError("artifacts must be a non-empty list")
    seen = set()
    for item in manifest["artifacts"]:
        if not isinstance(item, dict):
            raise ValueError("artifact entry must be an object")
        relative = safe_relative(str(item.get("path", ""))).as_posix()
        if relative in seen:
            raise ValueError(f"duplicate artifact: {relative}")
        seen.add(relative)
        size = item.get("size_bytes")
        if not isinstance(size, int) or isinstance(size, bool) or size < 0:
            raise ValueError(f"invalid size: {relative}")
        digest = str(item.get("sha256", ""))
        if not re.fullmatch(r"[a-f0-9]{64}", digest):
            raise ValueError(f"invalid SHA-256: {relative}")
        if item.get("storage") != "external_object_storage":
            raise ValueError(f"invalid storage type: {relative}")
        uri = str(item.get("storage_uri", ""))
        namespace, bucket, object_name = parse_object_uri(uri)
        prefix_namespace, prefix_bucket, _ = parse_object_uri(prefix)
        if (namespace, bucket) != (prefix_namespace, prefix_bucket):
            raise ValueError(f"artifact object is outside the declared bucket: {relative}")
        if not object_name.startswith(expected_prefix):
            raise ValueError(f"artifact object is outside the backup prefix: {relative}")


def load_manifest(path: Path) -> dict:
    try:
        manifest = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        raise ValueError(f"cannot read manifest: {exc}") from exc
    validate_manifest(manifest)
    return manifest


def verify_checkpoint_directory(manifest: dict, root: Path) -> int:
    prefix = safe_storage_uri(str(manifest["storage"]["object_prefix"]))
    current = scan_checkpoint(root, prefix, manifest["backup_id"])
    expected_by_path = {item["path"]: item for item in manifest["artifacts"]}
    current_by_path = {item["path"]: item for item in current}
    missing = sorted(set(expected_by_path) - set(current_by_path))
    extra = sorted(set(current_by_path) - set(expected_by_path))
    if missing:
        raise ValueError(f"checkpoint is missing files: {missing[:10]}")
    if extra:
        raise ValueError(f"checkpoint contains files not recorded in manifest: {extra[:10]}")
    for relative, expected in expected_by_path.items():
        actual = current_by_path[relative]
        if actual["size_bytes"] != expected["size_bytes"]:
            raise ValueError(f"size mismatch: {relative}")
        if actual["sha256"] != expected["sha256"]:
            raise ValueError(f"SHA-256 mismatch: {relative}")
        if actual["storage_uri"] != expected["storage_uri"]:
            raise ValueError(f"object URI mismatch: {relative}")
    return len(expected_by_path)


def atomic_write_json(path: Path, payload: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    temporary = path.with_name(path.name + ".tmp")
    temporary.write_text(json.dumps(payload, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    os.replace(temporary, path)


def command_create(args: argparse.Namespace) -> None:
    root = Path(args.checkpoint_dir).resolve(strict=True)
    if not root.is_dir():
        raise ValueError("checkpoint-dir must be a directory")
    output = Path(args.output).resolve()
    if output == root or root in output.parents:
        raise ValueError("manifest output must be outside checkpoint-dir")
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]{2,79}", args.backup_id):
        raise ValueError("backup_id must contain 3-80 safe characters")
    if args.generation < 0:
        raise ValueError("generation must be non-negative")
    prefix = safe_storage_uri(args.storage_uri)
    artifacts = scan_checkpoint(root, prefix, args.backup_id)
    config_sha = sha256_file(Path(args.training_config).resolve(strict=True))[0] if args.training_config else ""
    evaluation_sha = sha256_file(Path(args.evaluation_report).resolve(strict=True))[0] if args.evaluation_report else ""
    parent_ids = [value.strip() for value in args.parent_ids.split(",") if value.strip()]
    if len(parent_ids) != len(set(parent_ids)):
        raise ValueError("parent IDs must be unique")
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
            "agent_id": args.agent_id,
            "base_model": args.base_model,
            "base_model_revision": args.base_model_revision,
            "tokenizer": args.tokenizer,
            "tokenizer_revision": args.tokenizer_revision,
        },
        "lineage": {
            "parent_ids": parent_ids,
            "mutation_id": args.mutation_id,
            "selection_score": args.selection_score,
        },
        "training": {
            "run_id": args.run_id,
            "config_sha256": config_sha,
        },
        "evaluation": {
            "report_sha256": evaluation_sha,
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
            "method": "Streaming SHA-256 and exact file-set verification.",
        },
    }
    validate_manifest(manifest)
    if verify_checkpoint_directory(manifest, root) != len(artifacts):
        raise ValueError("checkpoint verification failed immediately after manifest creation")
    atomic_write_json(output, manifest)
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
    checked = verify_checkpoint_directory(manifest, root)
    print(json.dumps({
        "status": "local_checkpoint_verified",
        "backup_id": manifest["backup_id"],
        "files_checked": checked,
        "exact_file_set": True,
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
    create.add_argument("--agent-id", default="")
    create.add_argument("--parent-ids", default="")
    create.add_argument("--mutation-id", default="")
    create.add_argument("--selection-score", type=float)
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
