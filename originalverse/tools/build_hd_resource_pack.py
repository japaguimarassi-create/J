import argparse
import io
import json
import zipfile
from pathlib import Path
from PIL import Image


def target_size(path: str, size: tuple[int, int]) -> tuple[int, int]:
    width, height = size
    if "/textures/entity/" in path:
        scale = max(1, min(8, 512 // max(width, height)))
    elif "/textures/block/" in path or "/textures/item/" in path:
        scale = max(1, min(8, 128 // max(width, height)))
    else:
        scale = 1
    return width * scale, height * scale


def build(source: Path, output: Path) -> int:
    converted = 0
    manifest = []
    with zipfile.ZipFile(source, "r") as archive, zipfile.ZipFile(output, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as result:
        for entry in archive.infolist():
            payload = archive.read(entry.filename)
            if entry.filename.lower().endswith(".png") and "/textures/" in entry.filename:
                image = Image.open(io.BytesIO(payload)).convert("RGBA")
                original = image.size
                target = target_size(entry.filename, original)
                if target != original:
                    image = image.resize(target, Image.Resampling.NEAREST)
                    buffer = io.BytesIO()
                    image.save(buffer, "PNG", optimize=True)
                    payload = buffer.getvalue()
                    converted += 1
                    manifest.append({"path": entry.filename, "from": list(original), "to": list(target)})
            result.writestr(entry, payload)
        result.writestr("HD_README.txt", "OriginalVerse HD Resource Pack — visual foundation\nMinecraft Java 1.20.1 / pack_format 15\n\nThis edition preserves original artwork and UV layouts while increasing pixel resolution with nearest-neighbour scaling. It does not claim to add anatomical detail or replace the planned custom 3D model and animation pipeline. Entity textures target up to 512 px on the longest side; block and item textures target up to 128 px.\n\nDMZ HD and Ultimate JujutsuCraft were visual and technical references only. No files from those packs are included.\n")
        result.writestr("originalverse_hd_manifest.json", json.dumps({"version": "0.2.0-hd-foundation", "minecraft": "1.20.1", "pack_format": 15, "converted_textures": converted, "conversion": "nearest-neighbour; UV-preserving; no geometry changes", "textures": manifest}, indent=2))
    return converted


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("source", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    print(f"Converted {build(args.source, args.output)} textures")
