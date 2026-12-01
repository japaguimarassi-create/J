#!/usr/bin/env python3
from __future__ import annotations

import argparse
import hashlib
import json
import os
import sys
import tempfile
from pathlib import Path, PurePosixPath
from urllib.parse import urlsplit

sys.path.insert(0, str(Path(__file__).resolve().parent))
import checkpoint_manifest

CHUNK_SIZE = 8 * 1024 * 1024


def object_coordinates(uri: str) -> tuple[str, str, str]:
    return checkpoint_manifest.parse_object_uri(uri)


def stream_sha256(response, destination: Path | None = None) -> tuple[str, int]:
    raw = getattr(response.data, "raw", None)
    if raw is None or not hasattr(raw, "stream"):
        raise ValueError("OCI response did not provide a streaming body")
    digest = hashlib.sha256()
    total = 0
    temporary = None
    output = None
    try:
        if destination is not None:
            destination.parent.mkdir(parents=True, exist_ok=True)
            fd, temporary_name = tempfile.mkstemp(prefix=destination.name + ".npe-", suffix=".tmp", dir=destination.parent)
            temporary = Path(temporary_name)
            output = os.fdopen(fd, "wb")
        for chunk in raw.stream(CHUNK_SIZE, decode_content=False):
            if not chunk:
                continue
            digest.update(chunk)
            total += len(chunk)
            if output is not None:
                output.write(chunk)
        if output is not None:
            output.flush()
            os.fsync(output.fileno())
            output.close()
            output = None
            os.replace(temporary, destination)
            temporary = None
        return digest.hexdigest(), total
    finally:
        if output is not None:
            output.close()
        if temporary is not None:
            temporary.unlink(missing_ok=True)
        close = getattr(raw, "close", None)
        if callable(close):
            close()


def remote_digest(client, uri: str) -> tuple[str, int]:
    namespace, bucket, object_name = object_coordinates(uri)
    response = client.get_object(namespace, bucket, object_name)
    return stream_sha256(response)


def verify_remote(client, manifest: dict) -> tuple[int, int]:
    count = 0
    total = 0
    for item in manifest["artifacts"]:
        digest, size = remote_digest(client, item["storage_uri"])
        if size != item["size_bytes"]:
            raise ValueError(f"remote size mismatch: {item['path']}")
        if digest != item["sha256"]:
            raise ValueError(f"remote SHA-256 mismatch: {item['path']}")
        count += 1
        total += size
    return count, total


def upload_and_verify(client, uploader, manifest: dict, checkpoint_dir: Path) -> tuple[int, int]:
    checkpoint_manifest.verify_checkpoint_directory(manifest, checkpoint_dir)
    count = 0
    total = 0
    for item in manifest["artifacts"]:
        local_path = checkpoint_dir.joinpath(*checkpoint_manifest.safe_relative(item["path"]).parts)
        namespace, bucket, object_name = object_coordinates(item["storage_uri"])
        already_exists = False
        try:
            client.head_object(namespace, bucket, object_name)
            already_exists = True
        except Exception as exc:
            if getattr(exc, "status", None) != 404:
                raise
        if not already_exists:
            try:
                uploader.upload_file(
                    namespace,
                    bucket,
                    object_name,
                    str(local_path),
                    if_none_match="*",
                    opc_checksum_algorithm="SHA256",
                    metadata={"npe-sha256": item["sha256"]},
                )
            except Exception:
                digest, size = remote_digest(client, item["storage_uri"])
                if size != item["size_bytes"] or digest != item["sha256"]:
                    raise
        digest, size = remote_digest(client, item["storage_uri"])
        if size != item["size_bytes"]:
            raise ValueError(f"read-back size mismatch: {item['path']}")
        if digest != item["sha256"]:
            raise ValueError(f"read-back SHA-256 mismatch: {item['path']}")
        count += 1
        total += size
    return count, total


def load_oci(args):
    try:
        import oci
    except ImportError as exc:
        raise RuntimeError("OCI SDK is missing. Install requirements-oci.txt before using this command.") from exc
    if args.auth_mode == "instance-principal":
        signer = oci.auth.signers.InstancePrincipalsSecurityTokenSigner()
        client = oci.object_storage.ObjectStorageClient(config={}, signer=signer)
    else:
        config = oci.config.from_file(
            file_location=os.path.expanduser(args.config_file),
            profile_name=args.profile,
        )
        client = oci.object_storage.ObjectStorageClient(config)
    return oci, client


def save_verified_manifest(path: Path, manifest: dict) -> None:
    manifest["storage"]["upload_status"] = "verified"
    manifest["storage"]["remote_readback_verified"] = True
    manifest["verification"]["status"] = "remote_verified"
    manifest["verification"]["method"] = "Every remote object was streamed back and matched byte size and SHA-256."
    from datetime import datetime, timezone
    manifest["verification"]["verified_at_utc"] = datetime.now(timezone.utc).replace(microsecond=0).isoformat().replace("+00:00", "Z")
    checkpoint_manifest.atomic_write_json(path, manifest)


def command_upload(args) -> None:
    path = Path(args.manifest).resolve(strict=True)
    manifest = checkpoint_manifest.load_manifest(path)
    if manifest["storage"]["provider"] != "oci":
        raise ValueError("manifest storage provider must be oci")
    root = Path(args.checkpoint_dir).resolve(strict=True)
    checkpoint_manifest.verify_checkpoint_directory(manifest, root)
    oci, client = load_oci(args)
    upload_client = (
        oci.object_storage.ObjectStorageClient(
            config={},
            signer=oci.auth.signers.InstancePrincipalsSecurityTokenSigner(),
        )
        if args.auth_mode == "instance-principal"
        else oci.object_storage.ObjectStorageClient(
            oci.config.from_file(
                file_location=os.path.expanduser(args.config_file),
                profile_name=args.profile,
            )
        )
    )
    uploader = oci.object_storage.UploadManager(
        upload_client,
        allow_parallel_uploads=True,
        parallel_process_count=args.parallel_parts,
    )
    count, total = upload_and_verify(client, uploader, manifest, root)
    save_verified_manifest(path, manifest)
    print(json.dumps({
        "status": "uploaded_and_remote_verified",
        "backup_id": manifest["backup_id"],
        "objects_verified": count,
        "total_bytes": total,
        "manifest": str(path),
    }, indent=2))


def command_verify_remote(args) -> None:
    manifest = checkpoint_manifest.load_manifest(Path(args.manifest).resolve(strict=True))
    if manifest["storage"]["provider"] != "oci":
        raise ValueError("manifest storage provider must be oci")
    oci, client = load_oci(args)
    count, total = verify_remote(client, manifest)
    print(json.dumps({
        "status": "remote_verified",
        "backup_id": manifest["backup_id"],
        "objects_verified": count,
        "total_bytes": total,
    }, indent=2))


def command_download(args) -> None:
    manifest_path = Path(args.manifest).resolve(strict=True)
    manifest = checkpoint_manifest.load_manifest(manifest_path)
    if manifest["storage"]["provider"] != "oci":
        raise ValueError("manifest storage provider must be oci")
    destination = Path(args.destination).resolve()
    destination.mkdir(parents=True, exist_ok=True)
    oci, client = load_oci(args)
    downloaded = 0
    total = 0
    for item in manifest["artifacts"]:
        relative = checkpoint_manifest.safe_relative(item["path"])
        target = destination.joinpath(*relative.parts)
        cursor = destination
        for part in relative.parts[:-1]:
            cursor = cursor / part
            if cursor.is_symlink():
                raise ValueError(f"symlink directory rejected: {cursor}")
        if target.is_symlink():
            raise ValueError(f"symlink target rejected: {target}")
        if target.exists() and not args.overwrite:
            raise FileExistsError(f"target already exists: {target}")
        namespace, bucket, object_name = object_coordinates(item["storage_uri"])
        temporary_target = target.with_name(target.name + ".npe-verified-download")
        if temporary_target.exists():
            temporary_target.unlink()
        response = client.get_object(namespace, bucket, object_name)
        try:
            digest, size = stream_sha256(response, temporary_target)
            if size != item["size_bytes"] or digest != item["sha256"]:
                raise ValueError(f"download integrity check failed: {item['path']}")
            os.replace(temporary_target, target)
        finally:
            temporary_target.unlink(missing_ok=True)
        downloaded += 1
        total += size
    print(json.dumps({
        "status": "downloaded_and_verified",
        "backup_id": manifest["backup_id"],
        "objects_downloaded": downloaded,
        "total_bytes": total,
        "destination": str(destination),
    }, indent=2))


def add_auth_arguments(parser):
    parser.add_argument("--auth-mode", choices=["config", "instance-principal"], default="config")
    parser.add_argument("--config-file", default="~/.oci/config")
    parser.add_argument("--profile", default="DEFAULT")


def build_parser():
    parser = argparse.ArgumentParser(description="Upload, verify and restore NPE checkpoint objects in OCI Object Storage")
    sub = parser.add_subparsers(dest="command", required=True)

    upload = sub.add_parser("upload")
    upload.add_argument("--manifest", required=True)
    upload.add_argument("--checkpoint-dir", required=True)
    upload.add_argument("--parallel-parts", type=int, default=2)
    add_auth_arguments(upload)
    upload.set_defaults(func=command_upload)

    verify = sub.add_parser("verify-remote")
    verify.add_argument("--manifest", required=True)
    add_auth_arguments(verify)
    verify.set_defaults(func=command_verify_remote)

    download = sub.add_parser("download")
    download.add_argument("--manifest", required=True)
    download.add_argument("--destination", required=True)
    download.add_argument("--overwrite", action="store_true")
    add_auth_arguments(download)
    download.set_defaults(func=command_download)
    return parser


def main() -> int:
    args = build_parser().parse_args()
    if getattr(args, "parallel_parts", 1) < 1:
        print("ERROR: parallel-parts must be at least 1", file=sys.stderr)
        return 2
    try:
        args.func(args)
        return 0
    except (OSError, ValueError, RuntimeError, json.JSONDecodeError) as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
