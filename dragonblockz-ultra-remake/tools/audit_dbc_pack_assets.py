import argparse
import collections
import json
import pathlib
import tempfile
import urllib.request
import zipfile
from PIL import Image, ImageDraw, ImageFont

PACK_URL = "https://cdn.modrinth.com/data/nZdsLVQX/versions/ZeuCrViq/DBC%20Reimagined%20V4.zip"
IMAGE_WORDS = ("player", "npc", "master", "mob", "entity", "skin", "hair", "face", "armor", "clothes", "model", "saiyan", "namek", "majin", "frieza", "piccolo", "goku", "vegeta", "trunks", "gohan")

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--out", default="build/dbc-pack-audit")
    args = parser.parse_args()
    out = pathlib.Path(args.out)
    out.mkdir(parents=True, exist_ok=True)
    archive = out / "dbc-reimagined-v4-source.zip"
    request = urllib.request.Request(PACK_URL, headers={"User-Agent": "DBZUR-Texture-Audit/1.0"})
    with urllib.request.urlopen(request, timeout=90) as response, archive.open("wb") as target:
        while True:
            chunk = response.read(1024 * 1024)
            if not chunk:
                break
            target.write(chunk)
    if not zipfile.is_zipfile(archive):
        raise SystemExit("Downloaded source is not a valid ZIP archive")
    with zipfile.ZipFile(archive) as package:
        bad = package.testzip()
        if bad:
            raise SystemExit(f"Corrupt archive member: {bad}")
        names = package.namelist()
        license_names = [name for name in names if pathlib.PurePosixPath(name).name.lower() in {"license", "license.txt", "license.md", "copying", "notice", "credits.txt", "readme.md"}]
        license_dir = out / "source-notices"
        license_dir.mkdir(exist_ok=True)
        notices = {}
        for name in license_names:
            if package.getinfo(name).file_size > 500_000:
                continue
            data = package.read(name)
            notices[name] = data.decode("utf-8", "replace")
            (license_dir / (pathlib.PurePosixPath(name).name or "NOTICE.txt")).write_bytes(data)
        images = []
        sizes = collections.Counter()
        for name in names:
            if name.endswith("/"):
                continue
            if pathlib.PurePosixPath(name).suffix.lower() not in {".png", ".jpg", ".jpeg", ".webp"}:
                continue
            info = package.getinfo(name)
            if info.file_size > 15_000_000:
                continue
            try:
                from io import BytesIO
                image = Image.open(BytesIO(package.read(name))).convert("RGBA")
                size = image.size
            except Exception:
                continue
            sizes[f"{size[0]}x{size[1]}"] += 1
            images.append((name, image.copy(), info.file_size, size))
        if not images:
            raise SystemExit("No readable texture images found in the source archive")
        rows = []
        for name, image, byte_size, size in images:
            lowered = name.lower()
            rows.append({
                "path": name,
                "bytes": byte_size,
                "width": size[0],
                "height": size[1],
                "candidate": any(word in lowered for word in IMAGE_WORDS)
            })
        (out / "asset-inventory.json").write_text(json.dumps({
            "source": PACK_URL,
            "archive_bytes": archive.stat().st_size,
            "image_count": len(images),
            "dimensions": dict(sizes),
            "notice_files": license_names,
            "notice_text": notices,
            "images": rows
        }, indent=2, ensure_ascii=False), encoding="utf-8")
        (out / "archive-index.txt").write_text("\n".join(names), encoding="utf-8")
        candidates = [item for item in images if any(word in item[0].lower() for word in IMAGE_WORDS)]
        if not candidates:
            candidates = images
        font = ImageFont.load_default()
        sheet_dir = out / "contact-sheets"
        sheet_dir.mkdir(exist_ok=True)
        batch_size = 48
        for page, start in enumerate(range(0, len(candidates), batch_size), 1):
            batch = candidates[start:start + batch_size]
            cols, tile_w, tile_h = 6, 184, 172
            sheet = Image.new("RGB", (cols * tile_w, 8 * tile_h), (31, 35, 44))
            draw = ImageDraw.Draw(sheet)
            for index, (name, image, _, _) in enumerate(batch):
                x = (index % cols) * tile_w
                y = (index // cols) * tile_h
                preview = image.copy()
                preview.thumbnail((tile_w - 16, tile_h - 42), Image.Resampling.NEAREST)
                px = x + (tile_w - preview.width) // 2
                py = y + 6 + (tile_h - 42 - preview.height) // 2
                sheet.paste(preview, (px, py), preview if preview.mode == "RGBA" else None)
                label = name.replace("\\", "/")
                if len(label) > 28:
                    label = "…" + label[-27:]
                draw.text((x + 5, y + tile_h - 30), label, fill=(236, 239, 245), font=font)
            sheet.save(sheet_dir / f"textures-{page:02d}.jpg", quality=92)
        summary = [
            f"Archive size: {archive.stat().st_size} bytes",
            f"Readable images: {len(images)}",
            f"Candidate character/gear images: {len(candidates)}",
            "Dimensions:"
        ]
        summary.extend(f"  {key}: {value}" for key, value in sorted(sizes.items()))
        summary.append("License/notice files:")
        summary.extend(f"  {name}" for name in license_names)
        (out / "AUDIT.txt").write_text("\n".join(summary), encoding="utf-8")
        print("\n".join(summary))

if __name__ == "__main__":
    main()
