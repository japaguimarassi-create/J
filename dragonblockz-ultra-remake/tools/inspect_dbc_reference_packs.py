import json
import sys
import zipfile
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

OUTPUT = Path("dbc-reference-audit")
OUTPUT.mkdir(parents=True, exist_ok=True)

def inspect_archive(label, archive_path):
    archive_path = Path(archive_path)
    records = []
    notices = []
    with zipfile.ZipFile(archive_path) as archive:
        for item in archive.infolist():
            if item.is_dir():
                continue
            name = item.filename
            lower = name.lower()
            if any(token in Path(name).name.lower() for token in ("license", "licence", "notice", "credit", "readme")):
                if item.file_size <= 256_000:
                    try:
                        content = archive.read(item).decode("utf-8", "replace")
                        notices.append({"path": name, "content": content})
                    except Exception:
                        pass
            if not lower.endswith(".png"):
                continue
            width = height = None
            try:
                with archive.open(item) as stream:
                    image = Image.open(stream)
                    width, height = image.size
                    image.verify()
            except Exception:
                pass
            records.append({
                "path": name,
                "size": item.file_size,
                "width": width,
                "height": height,
                "candidate": any(token in lower for token in (
                    "player", "npc", "master", "enemy", "mob", "race",
                    "saiyan", "namek", "arcosian", "majin", "human",
                    "hair", "face", "andro", "frieza", "cell", "buu"
                ))
            })
    return {"label": label, "archive": archive_path.name, "png_count": len(records),
            "images": records, "notices": notices}


def create_contact_sheet(archive_path, output_path, limit=120):
    candidates = []
    with zipfile.ZipFile(archive_path) as archive:
        for item in archive.infolist():
            lower = item.filename.lower()
            if item.is_dir() or not lower.endswith(".png"):
                continue
            if not any(token in lower for token in ("/npcs/", "/cc/", "/armor/", "dbznpctext/textures/")):
                continue
            if item.file_size > 12000000:
                continue
            candidates.append(item)
        candidates.sort(key=lambda entry: (
            0 if "/npcs/" in entry.filename.lower() else 1,
            0 if "dbznpctext/textures/" in entry.filename.lower() else 1,
            entry.filename.lower()
        ))
        candidates = candidates[:limit]
        columns = 5
        cell_width = 200
        cell_height = 156
        rows = max(1, (len(candidates) + columns - 1) // columns)
        sheet = Image.new("RGB", (columns * cell_width, rows * cell_height), (28, 32, 42))
        draw = ImageDraw.Draw(sheet)
        font = ImageFont.load_default()
        for index, item in enumerate(candidates):
            x = (index % columns) * cell_width
            y = (index // columns) * cell_height
            draw.rectangle((x + 4, y + 4, x + cell_width - 5, y + 122), fill=(58, 64, 78))
            try:
                with archive.open(item) as stream:
                    source = Image.open(stream).convert("RGBA")
                    dimensions = f"{source.width}x{source.height}"
                    source.thumbnail((184, 108), Image.Resampling.LANCZOS)
                    checker = Image.new("RGBA", (184, 108), (210, 210, 210, 255))
                    checker_draw = ImageDraw.Draw(checker)
                    for cy in range(0, 108, 8):
                        for cx in range(0, 184, 8):
                            if (cx // 8 + cy // 8) % 2:
                                checker_draw.rectangle((cx, cy, cx + 7, cy + 7), fill=(175, 175, 175, 255))
                    checker.alpha_composite(source, ((184 - source.width) // 2, (108 - source.height) // 2))
                    sheet.paste(checker.convert("RGB"), (x + 8, y + 8))
                short_name = item.filename.replace("assets/jinryuudragonbc/", "")
                if len(short_name) > 31:
                    short_name = "…" + short_name[-30:]
                draw.text((x + 8, y + 124), short_name, font=font, fill=(240, 241, 245))
                draw.text((x + 8, y + 140), dimensions, font=font, fill=(180, 197, 216))
            except Exception as error:
                draw.text((x + 8, y + 130), f"Could not preview: {error}", font=font, fill=(255, 120, 120))
        output_path = Path(output_path)
        output_path.parent.mkdir(parents=True, exist_ok=True)
        sheet.save(output_path, optimize=True)
    return len(candidates)


def extract_samples(label, archive_path, sample_paths):
    extracted = []
    with zipfile.ZipFile(archive_path) as archive:
        names = set(archive.namelist())
        for source_path in sample_paths:
            if source_path not in names:
                continue
            target = OUTPUT / "source-samples" / label / Path(source_path).name
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(archive.read(source_path))
            extracted.append({"source": source_path, "file": str(target.relative_to(OUTPUT))})
    return extracted

def main():
    if len(sys.argv) != 3:
        raise SystemExit("usage: inspect_dbc_reference_packs.py <diogo-pack.zip> <reimagined-pack.zip>")
    packs = [
        inspect_archive("Diogo92 HD", sys.argv[1]),
        inspect_archive("DBC Reimagined V4", sys.argv[2]),
    ]
    (OUTPUT / "manifest.json").write_text(json.dumps(packs, ensure_ascii=False, indent=2), encoding="utf-8")
    diogo_count = create_contact_sheet(sys.argv[1], OUTPUT / "diogo92-hd-contact-sheet.png")
    reimagined_count = create_contact_sheet(sys.argv[2], OUTPUT / "dbc-reimagined-v4-contact-sheet.png")
    diogo_samples = extract_samples("diogo92-hd", sys.argv[1], [
        "assets/jinryuudragonbc/npcs/goku.png",
        "assets/jinryuudragonbc/npcs/vegeta.png",
        "assets/jinryuudragonbc/npcs/piccolo1.png",
        "assets/jinryuudragonbc/npcs/redribbon_soldier.png",
        "assets/jinryuudragonbc/npcs/tien_shinhan.png",
        "assets/jinryuudragonbc/armor/namek_1jbra.png",
    ])
    reimagined_samples = extract_samples("dbc-reimagined-v4", sys.argv[2], [
        "assets/jinryuudragonbc/npcs/nappa.png",
        "assets/jinryuudragonbc/npcs/raditz.png",
        "assets/jinryuudragonbc/npcs/piccolo1.png",
        "assets/jinryuudragonbc/npcs/namek01.png",
        "assets/jinryuudragonbc/npcs/saiyan01.png",
        "assets/jinryuudragonbc/npcs/c16.png",
        "assets/jinryuudragonbc/npcs/kami.png",
        "assets/jinryuudragonbc/npcs/redribbon_soldier.png",
        "assets/jinryuudragonbc/npcs/yamcha1.png",
        "assets/jinryuudragonbc/cc/majin/majin.png"
    ])
    (OUTPUT / "sample_manifest.json").write_text(
        json.dumps({"Diogo92 HD": diogo_samples, "DBC Reimagined V4": reimagined_samples},
                   ensure_ascii=False, indent=2), encoding="utf-8"
    )
    lines = ["# DBC community texture pack inventory", "", f"Contact sheets: Diogo92 HD ({diogo_count} images), DBC Reimagined V4 ({reimagined_count} images).", "", "## Compatibility gate", "", "The sampled NPC atlases are character/model UV maps, not interchangeable Minecraft player skins. Aspect ratio and image dimensions alone do not prove UV compatibility with the 1.20.1 actor rig. These files are retained for inspection only and are not copied into the mod JAR.", ""]
    for pack in packs:
        lines += [f"## {pack['label']}", f"Archive: {pack['archive']}", f"PNG files: {pack['png_count']}", ""]
        lines += ["| Source path | Dimensions | Bytes |", "|---|---:|---:|"]
        for image in pack["images"]:
            if image["candidate"]:
                lines.append(f"| {image['path']} | {image['width']}×{image['height']} | {image['size']} |")
        lines.append("")
        lines += [f"### License/credit documents: {len(pack['notices'])}"]
        for notice in pack["notices"]:
            lines += [f"#### {notice['path']}", "", notice["content"], ""]
    (OUTPUT / "REPORT.md").write_text("\n".join(lines), encoding="utf-8")
    print("\n".join([f"{p['label']}: {p['png_count']} PNG files" for p in packs]))
    print(f"Inventory written to {OUTPUT}")

if __name__ == "__main__":
    main()
