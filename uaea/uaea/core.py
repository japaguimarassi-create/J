from __future__ import annotations

import hashlib
import json
import mimetypes
import os
import stat
import zipfile
from datetime import datetime, timezone
from pathlib import Path, PurePosixPath
from typing import Any
from uuid import uuid4

from . import BUNDLE_FORMAT, __version__

MAX_FILES = 500
MAX_FILE_BYTES = 20 * 1024 * 1024
MAX_TOTAL_BYTES = 100 * 1024 * 1024
MAX_BUNDLE_BYTES = 120 * 1024 * 1024


class BundleError(ValueError):
    pass


def sha256_bytes(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def _safe_name(name: str) -> str:
    path = PurePosixPath(name.replace("\\", "/"))
    if path.is_absolute() or not path.parts or any(part in ("", ".", "..") for part in path.parts):
        raise BundleError(f"Unsafe path: {name}")
    if ":" in path.parts[0] or "\x00" in name:
        raise BundleError(f"Unsafe path: {name}")
    return path.as_posix()


def _collect(source: Path) -> list[tuple[str, bytes]]:
    if not source.exists():
        raise BundleError(f"Input does not exist: {source}")
    if source.is_symlink():
        raise BundleError("Symbolic links are not accepted")
    if source.is_file():
        candidates = [(source.name, source)]
    elif source.is_dir():
        candidates = []
        for current, dirs, files in os.walk(source, followlinks=False):
            current_path = Path(current)
            dirs[:] = sorted(d for d in dirs if not (current_path / d).is_symlink())
            for filename in sorted(files):
                path = current_path / filename
                if path.is_symlink() or not path.is_file():
                    raise BundleError(f"Unsupported filesystem entry: {path}")
                candidates.append((path.relative_to(source).as_posix(), path))
    else:
        raise BundleError("Input must be a regular file or directory")
    if len(candidates) > MAX_FILES:
        raise BundleError(f"File count exceeds limit ({MAX_FILES})")
    total = 0
    items = []
    for relative, path in candidates:
        safe = _safe_name(relative)
        if path.stat().st_size > MAX_FILE_BYTES:
            raise BundleError(f"File exceeds per-file limit: {relative}")
        data = path.read_bytes()
        total += len(data)
        if total > MAX_TOTAL_BYTES:
            raise BundleError(f"Input exceeds total size limit ({MAX_TOTAL_BYTES} bytes)")
        items.append((safe, data))
    return items


def pack(source: str | Path, output: str | Path, task: str, source_uri: str | None = None) -> dict[str, Any]:
    source_input = Path(source).expanduser()
    if source_input.is_symlink():
        raise BundleError("Symbolic links are not accepted")
    source_path = source_input.resolve()
    output_path = Path(output).expanduser().resolve()
    if not task.strip():
        raise BundleError("Task description cannot be empty")
    if output_path == source_path or source_path in output_path.parents:
        raise BundleError("Output cannot be inside the input directory")
    files = _collect(source_path)
    records = []
    payloads = []
    for relative, data in files:
        archive_path = f"payload/{relative}"
        media_type = mimetypes.guess_type(relative)[0] or "application/octet-stream"
        records.append({"path": archive_path, "name": relative, "size": len(data), "sha256": sha256_bytes(data), "media_type": media_type})
        payloads.append((archive_path, data))
    manifest = {
        "format": BUNDLE_FORMAT,
        "bundle_id": str(uuid4()),
        "created_at": datetime.now(timezone.utc).isoformat(),
        "producer": {"name": "UAEA", "version": __version__},
        "task": {"description": task.strip(), "source_uri": source_uri},
        "policy": {"execution": "never-automatic", "network": "not-granted", "filesystem": "bundle-only", "untrusted_content": True},
        "limits": {"max_files": MAX_FILES, "max_file_bytes": MAX_FILE_BYTES, "max_total_bytes": MAX_TOTAL_BYTES},
        "files": records,
    }
    output_path.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(output_path, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=6) as archive:
        archive.writestr("manifest.json", json.dumps(manifest, ensure_ascii=False, indent=2).encode("utf-8"))
        archive.writestr("TASK.md", task.strip().encode("utf-8"))
        for archive_path, data in payloads:
            archive.writestr(archive_path, data)
    if output_path.stat().st_size > MAX_BUNDLE_BYTES:
        output_path.unlink(missing_ok=True)
        raise BundleError("Compressed bundle exceeds maximum size")
    return manifest


def verify(bundle: str | Path) -> dict[str, Any]:
    bundle_path = Path(bundle).expanduser().resolve()
    if not bundle_path.is_file() or bundle_path.stat().st_size > MAX_BUNDLE_BYTES:
        raise BundleError("Bundle is missing or exceeds maximum size")
    try:
        with zipfile.ZipFile(bundle_path, "r") as archive:
            infos = archive.infolist()
            names = [info.filename for info in infos]
            if len(names) != len(set(names)):
                raise BundleError("Bundle contains duplicate paths")
            if len(infos) > MAX_FILES + 2:
                raise BundleError("Bundle contains too many entries")
            for info in infos:
                _safe_name(info.filename)
                mode = info.external_attr >> 16
                if stat.S_ISLNK(mode):
                    raise BundleError("Symbolic links are not accepted")
                if info.file_size > MAX_FILE_BYTES and info.filename.startswith("payload/"):
                    raise BundleError("Payload file exceeds size limit")
            if "manifest.json" not in names or "TASK.md" not in names:
                raise BundleError("Required bundle metadata is missing")
            manifest = json.loads(archive.read("manifest.json"))
            if manifest.get("format") != BUNDLE_FORMAT:
                raise BundleError("Unsupported bundle format")
            records = manifest.get("files")
            if not isinstance(records, list) or len(records) > MAX_FILES:
                raise BundleError("Invalid file record list")
            expected = {"manifest.json", "TASK.md"}
            total = 0
            recorded_paths = set()
            for record in records:
                path = _safe_name(record["path"])
                if not path.startswith("payload/") or path in expected or path in recorded_paths:
                    raise BundleError("Invalid or duplicate payload path")
                recorded_paths.add(path)
                expected.add(path)
                info = archive.getinfo(path)
                if info.file_size != record["size"] or info.file_size > MAX_FILE_BYTES:
                    raise BundleError(f"Size mismatch: {path}")
                total += info.file_size
                if total > MAX_TOTAL_BYTES:
                    raise BundleError("Bundle exceeds total uncompressed size limit")
                if sha256_bytes(archive.read(path)) != record["sha256"]:
                    raise BundleError(f"SHA-256 mismatch: {path}")
            if set(names) != expected:
                raise BundleError("Bundle contains unlisted or missing entries")
            return {"valid": True, "bundle_id": manifest.get("bundle_id"), "files": len(records), "total_bytes": total, "manifest": manifest}
    except (zipfile.BadZipFile, KeyError, TypeError, json.JSONDecodeError) as exc:
        raise BundleError(f"Invalid bundle: {exc}") from exc


def unpack(bundle: str | Path, destination: str | Path) -> dict[str, Any]:
    result = verify(bundle)
    destination_path = Path(destination).expanduser().resolve()
    destination_path.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(Path(bundle).expanduser().resolve(), "r") as archive:
        paths = ["manifest.json", "TASK.md", *[r["path"] for r in result["manifest"]["files"]]]
        for name in paths:
            safe = _safe_name(name)
            target = (destination_path / safe).resolve()
            if destination_path not in target.parents:
                raise BundleError("Extraction path escapes destination")
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(archive.read(name))
    return result
