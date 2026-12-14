import argparse
import io
import json
import zipfile
import zlib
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


def add_material_microdetail(image: Image.Image, path: str) -> Image.Image:
    if "/textures/entity/" in path:
        return image
    result = image.convert("RGBA")
    pixels = result.load()
    width, height = result.size
    seed = zlib.crc32(path.encode("utf-8"))
    is_block = "/textures/block/" in path
    for y in range(height):
        for x in range(width):
            red, green, blue, alpha = pixels[x, y]
            if alpha == 0:
                continue
            grain = ((x * 17 + y * 29 + seed) % 9) - 4 if is_block else ((x * 11 + y * 7 + seed) % 5) - 2
            if is_block:
                grain += 2 if (x * 3 + y * 5 + seed) % 37 == 0 else 0
                if x == 0 or y == 0:
                    grain += 2
                elif x == width - 1 or y == height - 1:
                    grain -= 3
            pixels[x, y] = (
                max(0, min(255, red + grain)),
                max(0, min(255, green + grain)),
                max(0, min(255, blue + grain)),
                alpha
            )
    return result


def scale_face_uv(face: dict, scale: int) -> dict:
    result = dict(face)
    result["uv"] = [round(float(value) * scale, 4) for value in face["uv"]]
    if "uv_size" in face:
        result["uv_size"] = [round(float(value) * scale, 4) for value in face["uv_size"]]
    return result


def box_uv_to_faces(uv: list, size: list) -> dict:
    u, v = (float(uv[0]), float(uv[1]))
    x, y, z = (float(size[0]), float(size[1]), float(size[2]))
    return {
        "west": {"uv": [u, v + z], "uv_size": [z, y]},
        "north": {"uv": [u + z, v + z], "uv_size": [x, y]},
        "east": {"uv": [u + z + x, v + z], "uv_size": [z, y]},
        "south": {"uv": [u + z + x + z, v + z], "uv_size": [x, y]},
        "up": {"uv": [u + z, v], "uv_size": [x, z]},
        "down": {"uv": [u + z + x, v], "uv_size": [x, z]}
    }


def scale_geo_model(payload: bytes, scale: int) -> bytes:
    document = json.loads(payload.decode("utf-8"))
    for geometry in document.get("minecraft:geometry", []):
        description = geometry.get("description", {})
        description["texture_width"] = int(description.get("texture_width", 64) * scale)
        description["texture_height"] = int(description.get("texture_height", 64) * scale)
        for bone in geometry.get("bones", []):
            for cube in bone.get("cubes", []):
                uv = cube.get("uv")
                if isinstance(uv, list) and len(uv) == 2:
                    uv = box_uv_to_faces(uv, cube.get("size", [0, 0, 0]))
                if isinstance(uv, dict):
                    cube["uv"] = {face: scale_face_uv(data, scale) for face, data in uv.items()}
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
                    image = add_material_microdetail(image, name)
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
            "Entity textures are scaled to 512 px and block/item textures to 128 px. Automatic box UVs are "
            "converted into explicit per-face UV rectangles; UV origins and uv_size values are scaled with "
            "the PNG atlas and geo texture dimensions. Nearest-neighbour scaling preserves original pixels "
            "and adds restrained deterministic micrograin to block/item surfaces; this is procedural material finishing, not hand-painted new artwork.\n\n"
            "DMZ HD and Ultimate JujutsuCraft were visual/technical references only. No files from those packs are included.\n"
        )
        result.writestr(
            "originalverse_hd_manifest.json",
            json.dumps({
                "version": "0.3.0-geckolib-hd",
                "minecraft": "Java 1.20.1",
                "loader": "Forge 47.4.28",
                "geckolib": "4.8.6",
                "pack_format": 15,
                "converted_textures": converted,
                "conversion": "nearest-neighbour; deterministic block/item micrograin; explicit per-face UV rectangles scaled with PNG atlas",
                "models": "24 creature archetypes + 20 NPC archetypes; 12 family + 6 role templates",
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
