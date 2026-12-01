#!/usr/bin/env bash
set -Eeuo pipefail

if [[ "$#" -lt 2 || "$#" -gt 3 ]]; then
  printf 'Usage: %s <checkpoint-directory> <output-directory> [label]\n' "$0" >&2
  exit 2
fi

source_dir="$(realpath "$1")"
output_dir="$(realpath -m "$2")"
label="${3:-checkpoint}"
timestamp="$(date -u +%Y%m%dT%H%M%SZ)"

if [[ ! "$label" =~ ^[A-Za-z0-9._-]+$ ]]; then
  printf 'Label may contain only letters, numbers, dots, underscores and hyphens.\n' >&2
  exit 2
fi

if [[ ! -d "$source_dir" ]]; then
  printf 'Checkpoint directory does not exist: %s\n' "$source_dir" >&2
  exit 1
fi

if [[ "$output_dir" == "$source_dir" || "$output_dir" == "$source_dir/"* ]]; then
  printf 'Output directory must not be inside the checkpoint directory.\n' >&2
  exit 1
fi

mkdir -p "$output_dir"
archive="$output_dir/${label}-${timestamp}.tar.gz"
temporary_archive="${archive}.tmp"

tar -C "$(dirname "$source_dir")" -czf "$temporary_archive" "$(basename "$source_dir")"
gzip -t "$temporary_archive"
mv "$temporary_archive" "$archive"

(
  cd "$output_dir"
  sha256sum "$(basename "$archive")" > "$(basename "$archive").sha256"
)

printf 'archive=%s\n' "$archive"
printf 'checksum=%s\n' "$archive.sha256"
printf 'size_bytes=%s\n' "$(stat -c '%s' "$archive")"
