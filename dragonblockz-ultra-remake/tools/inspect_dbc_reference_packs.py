import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

OUTPUT = Path("build/dbc-reference")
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

def main():
    if len(sys.argv) != 3:
        raise SystemExit("usage: inspect_dbc_reference_packs.py <diogo-pack.zip> <reimagined-pack.zip>")
    packs = [
        inspect_archive("Diogo92 HD", sys.argv[1]),
        inspect_archive("DBC Reimagined V4", sys.argv[2]),
    ]
    (OUTPUT / "manifest.json").write_text(json.dumps(packs, ensure_ascii=False, indent=2), encoding="utf-8")
    lines = ["# DBC community texture pack inventory", ""]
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
