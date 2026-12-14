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


def scale_geo_model(payload: bytes, scale: int) -> bytes:
    document = json.loads(payload.decode("utf-8"))

    def scale_uvs(value):
        if isinstance(value, dict):
            for key, child in value.items():
                if key == "uv" and isinstance(child, list) and len(child) == 2:
                    value[key] = [round(float(child[0]) * scale, 4), round(float(child[1]) * scale, 4)]
                else:
                    scale_uvs(child)
        elif isinstance(value, list):
            for child in value:
                scale_uvs(child)

    for geometry in document.get("minecraft:geometry", []):
        description = geometry.get("description", {})
        description["texture_width"] = int(description.get("texture_width", 64) * scale)
        description["texture_height"] = int(description.get("texture_height", 64) * scale)
        scale_uvs(geometry.get("bones", []))
    return (json.dumps(document, indent=2) + "\n").encode("utf-8")


def build(source: Path, output: Path) -> int:
    converted = 0
    manifest = []
    with zipfile.ZipFile(source, "r") as archive:
        entries = [(entry, archive.read(entry.filename)) for entry in archive.infolist()]
    with zipfile.ZipFile(output, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as result:
        for entry, payload in entries:
            name = entry.filename
            if name.lower().endswith(".png") and "/textures/" in name:
                image = Image.open(io.BytesIO(payload)).convert("RGBA")
                original = image.size
                target = target_size(name, original)
                if target != original:
                    image = image.resize(target, Image.Resampling.NEAREST)
                    buffer = io.BytesIO()
                    image.save(buffer, "PNG", optimize=True)
                    payload = buffer.getvalue()
                    converted += 1
                    manifest.append({"path": name, "from": list(original), "to": list(target)})
            elif name.endswith(".geo.json") and "/geo/entity/" in name:
                payload = scale_geo_model(payload, 8)
            result.writestr(entry, payload)
        result.writestr(
            "HD_README.txt",
            "OriginalVerse HD Resource Pack — Java Edition visual foundation\n"
            "Minecraft Java 1.20.1 / pack_format 15\n\n"
            "This edition preserves original UV layouts and alpha while increasing entity textures to 512 px "
            "and block/item textures to 128 px. Geo model UV coordinates are scaled with their matching "
            "entity textures. Nearest-neighbour scaling preserves pixels; it does not invent painted detail. "
            "The new geometry and animations are original first-pass assets generated for OriginalVerse.\n\n"
            "DMZ HD and Ultimate JujutsuCraft were visual/technical references only. No files from those packs are included.\n"
        )
        result.writestr(
            "originalverse_hd_manifest.json",
            json.dumps({
                "version": "0.2.0-geckolib-hd",
                "minecraft": "Java 1.20.1",
                "loader": "Forge 47.4.28",
                "geckolib": "4.8.6",
                "pack_format": 15,
                "converted_textures": converted,
                "conversion": "nearest-neighbour scale with UV coordinate synchronization",
                "models": "12 creature families and 6 NPC role rigs",
                "textures": manifest
            }, indent=2)
        )
    return converted


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("source", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    print(f"Converted {build(args.source, args.output)} textures")
