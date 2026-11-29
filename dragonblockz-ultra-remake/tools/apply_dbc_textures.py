import json
import zipfile
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

ROOT = Path("src/main/resources/assets/dbzur")
ACTORS = ROOT / "textures/entity/actors"
AUDIT = Path("dbc-reference-audit")
ERA_NAMES = ("classic", "z", "gt", "super")

DIogo = "diogo92"
REIMAGINED = "reimagined"

SOURCES = {
    "saiyan_vanguard_ally": {
        "classic": (DIogo, "assets/jinryuudragonbc/npcs/goku.png"),
        "z": (DIogo, "assets/jinryuudragonbc/npcs/goku_ssj.png"),
        "gt": (REIMAGINED, "assets/jinryuudragonbc/npcs/goku.png"),
        "super": (DIogo, "assets/jinryuudragonbc/npcs/goku_blue.png"),
    },
    "saiyan_raider": {
        "classic": (REIMAGINED, "assets/jinryuudragonbc/npcs/raditz.png"),
        "z": (DIogo, "assets/jinryuudragonbc/npcs/vegeta.png"),
        "gt": (DIogo, "assets/jinryuudragonbc/npcs/vegeta2.png"),
        "super": (DIogo, "assets/jinryuudragonbc/npcs/vegeta2_blue.png"),
    },
    "namekian_scout_ally": {
        era: (DIogo, "assets/jinryuudragonbc/npcs/piccolo1.png")
        for era in ERA_NAMES
    },
    "namekian_elder": {
        era: (DIogo, "assets/jinryuudragonbc/npcs/kami.png")
        for era in ERA_NAMES
    },
    "android_sentinel": {
        era: (REIMAGINED, "assets/jinryuudragonbc/npcs/c16.png")
        for era in ERA_NAMES
    },
    "galactic_soldier": {
        "classic": (REIMAGINED, "assets/jinryuudragonbc/npcs/soldier1.png"),
        "z": (REIMAGINED, "assets/jinryuudragonbc/npcs/soldier2.png"),
        "gt": (REIMAGINED, "assets/jinryuudragonbc/npcs/soldier3.png"),
        "super": (DIogo, "assets/jinryuudragonbc/npcs/general_blue.png"),
    },
    "demon_raider": {
        "classic": (REIMAGINED, "assets/jinryuudragonbc/npcs/hell01.png"),
        "z": (REIMAGINED, "assets/jinryuudragonbc/npcs/hell02.png"),
        "gt": (REIMAGINED, "assets/jinryuudragonbc/npcs/hell01.png"),
        "super": (REIMAGINED, "assets/jinryuudragonbc/npcs/hell02.png"),
    },
    "majin_outcast": {
        era: (REIMAGINED, "assets/jinryuudragonbc/cc/majin/majin.png")
        for era in ERA_NAMES
    },
}

ARCHIVES = {
    DIogo: Path("dbc-reference-downloads/diogo92-hd.zip"),
    REIMAGINED: Path("dbc-reference-downloads/dbc-reimagined-v4.zip"),
}

def read_classic_skin(archive, source_path):
    try:
        raw = archive.read(source_path)
    except KeyError as error:
        raise RuntimeError(f"Missing DBC texture: {source_path}") from error

    from io import BytesIO

    with Image.open(BytesIO(raw)) as original:
        image = original.convert("RGBA")
        width, height = image.size
        if width != height * 2 or width < 64 or height < 32:
            raise RuntimeError(
                f"Unsupported DBC skin atlas {source_path}: {width}x{height}; expected a 2:1 classic biped atlas"
            )
        if width > 4096 or height > 2048:
            raise RuntimeError(f"Texture dimensions exceed safe limits: {source_path}")
        skin = image.resize((64, 32), Image.Resampling.LANCZOS)

    atlas = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    atlas.alpha_composite(skin, (0, 0))
    atlas.paste(
        skin.crop((40, 16, 56, 32)).transpose(Image.Transpose.FLIP_LEFT_RIGHT),
        (32, 48)
    )
    atlas.paste(
        skin.crop((0, 16, 16, 32)).transpose(Image.Transpose.FLIP_LEFT_RIGHT),
        (16, 48)
    )
    return atlas

def make_actor_atlas(source_atlas, target_path):
    with Image.open(target_path) as current:
        target = current.convert("RGBA")
    if target.size != (128, 128):
        raise RuntimeError(f"Expected 128x128 actor atlas: {target_path}")
    target.paste(source_atlas, (0, 0))
    target.save(target_path, optimize=True)

def create_preview(records):
    columns = 4
    cell_width = 260
    cell_height = 190
    rows = (len(records) + columns - 1) // columns
    sheet = Image.new("RGB", (columns * cell_width, rows * cell_height), (22, 27, 38))
    draw = ImageDraw.Draw(sheet)
    font = ImageFont.load_default()
    for index, (actor, era, path) in enumerate(records):
        x = (index % columns) * cell_width
        y = (index // columns) * cell_height
        with Image.open(path) as source:
            crop = source.crop((0, 0, 64, 64)).resize((128, 128), Image.Resampling.NEAREST)
        checker = Image.new("RGBA", (128, 128), (208, 208, 208, 255))
        checker_draw = ImageDraw.Draw(checker)
        for cy in range(0, 128, 8):
            for cx in range(0, 128, 8):
                if (cx // 8 + cy // 8) % 2:
                    checker_draw.rectangle((cx, cy, cx + 7, cy + 7), fill=(174, 174, 174, 255))
        checker.alpha_composite(crop)
        sheet.paste(checker.convert("RGB"), (x + 8, y + 8))
        draw.text((x + 146, y + 24), actor, font=font, fill=(242, 244, 248))
        draw.text((x + 146, y + 42), era.upper(), font=font, fill=(170, 198, 224))
        draw.text((x + 146, y + 66), "DBC UV adapted", font=font, fill=(191, 201, 215))
    AUDIT.mkdir(parents=True, exist_ok=True)
    sheet.save(AUDIT / "applied-actor-textures-preview.png", optimize=True)

def main():
    for archive_path in ARCHIVES.values():
        if not archive_path.is_file():
            raise RuntimeError(f"DBC source archive not found: {archive_path}")

    archives = {key: zipfile.ZipFile(path) for key, path in ARCHIVES.items()}
    records = []
    manifest = []

    try:
        for actor, eras in SOURCES.items():
            for era in ERA_NAMES:
                source_key, source_path = eras[era]
                skin = read_classic_skin(archives[source_key], source_path)
                target = ACTORS / f"{actor}_{era}.png"
                if not target.is_file():
                    raise RuntimeError(f"Generated actor texture is missing: {target}")
                make_actor_atlas(skin, target)
                records.append((actor, era, target))
                manifest.append({
                    "actor": actor,
                    "era": era,
                    "source_pack": source_key,
                    "source_path": source_path,
                    "target_path": str(target),
                    "source_uv": "classic 64x32 biped",
                    "adaptation": "downsampled with Lanczos; mirrored left limbs into modern 64x64 UV slots; preserved custom 128x128 actor attachments"
                })
    finally:
        for archive in archives.values():
            archive.close()

    AUDIT.mkdir(parents=True, exist_ok=True)
    (AUDIT / "applied-textures.json").write_text(
        json.dumps(manifest, ensure_ascii=False, indent=2),
        encoding="utf-8"
    )
    create_preview(records)
    print(f"Applied {len(records)} DBC community textures to {len(SOURCES)} actor profiles across four eras.")
    print("Unmapped profiles retain their generated textures; no mismatched UV atlases were forced.")

if __name__ == "__main__":
    main()
