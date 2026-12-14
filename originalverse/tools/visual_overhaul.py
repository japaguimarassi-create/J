import argparse
import hashlib
import json
import random
import shutil
import zipfile
from pathlib import Path

from PIL import Image, ImageDraw

from asset_catalog import NPC_ARCHETYPES

SIZE = 128
CREATURE_PALETTES = {
    "cinerary": ((184, 133, 101), (47, 31, 29), (115, 54, 39), (255, 126, 58)),
    "crystal": ((191, 215, 226), (36, 66, 89), (80, 145, 176), (151, 246, 255)),
    "fungal": ((181, 166, 142), (51, 75, 54), (105, 137, 77), (210, 229, 127)),
    "aquatic": ((145, 190, 195), (21, 55, 72), (43, 121, 145), (109, 232, 225)),
    "metallic": ((174, 169, 156), (39, 44, 54), (105, 116, 126), (239, 184, 103)),
    "spiritual": ((193, 184, 208), (42, 37, 71), (99, 87, 145), (197, 170, 255)),
    "dimensional": ((159, 149, 185), (27, 21, 52), (83, 54, 127), (220, 132, 255)),
    "verdant": ((174, 178, 133), (37, 72, 46), (82, 132, 66), (190, 238, 123)),
    "aerial": ((193, 209, 217), (46, 65, 87), (107, 152, 183), (183, 232, 255)),
    "radiant": ((230, 217, 177), (76, 69, 47), (184, 158, 88), (255, 246, 179)),
    "draconic": ((196, 143, 108), (49, 29, 24), (135, 73, 43), (255, 181, 72)),
    "resonance": ((194, 180, 210), (49, 42, 85), (111, 98, 165), (205, 188, 255))
}
NPC_PALETTES = {
    "cinder_smith": ((192, 147, 112), (50, 36, 31), (105, 62, 43), (231, 139, 67)),
    "spirit_medic": ((224, 204, 177), (70, 91, 76), (128, 166, 126), (211, 241, 174)),
    "rune_scholar": ((204, 190, 157), (48, 44, 78), (86, 82, 143), (184, 174, 255)),
    "oni_exile": ((190, 130, 116), (35, 23, 30), (113, 45, 57), (235, 91, 105)),
    "frontier_guard": ((183, 144, 117), (42, 51, 60), (88, 101, 111), (210, 175, 111)),
    "relic_hunter": ((191, 154, 119), (52, 47, 40), (123, 92, 57), (227, 184, 98)),
    "beast_keeper": ((187, 168, 127), (39, 65, 46), (87, 123, 72), (181, 215, 126)),
    "rift_sentinel": ((165, 151, 184), (28, 24, 49), (77, 58, 119), (189, 126, 255)),
    "tide_priest": ((175, 198, 197), (28, 61, 73), (66, 122, 137), (125, 226, 221)),
    "ash_warden": ((175, 150, 130), (46, 36, 37), (101, 62, 49), (240, 121, 67)),
    "crystal_guide": ((195, 214, 225), (44, 66, 80), (88, 137, 161), (153, 235, 255)),
    "forest_envoy": ((190, 172, 133), (39, 65, 46), (91, 125, 67), (198, 222, 133)),
    "bounty_tracker": ((185, 147, 113), (48, 48, 45), (110, 88, 62), (216, 162, 88)),
    "astral_cartographer": ((215, 200, 173), (36, 45, 78), (86, 112, 164), (170, 207, 255)),
    "ruins_keeper": ((179, 165, 141), (48, 45, 42), (113, 101, 83), (217, 193, 144)),
    "wandering_duelist": ((196, 154, 127), (43, 31, 37), (111, 61, 74), (220, 153, 139)),
    "azure_veil_mentor": ((224, 205, 186), (25, 39, 65), (75, 105, 139), (93, 194, 255)),
    "crimson_curse_regent": ((211, 157, 130), (38, 22, 31), (123, 42, 64), (238, 61, 87)),
    "storm_oracle": ((217, 190, 160), (32, 52, 68), (57, 111, 139), (119, 232, 224)),
    "void_crowned": ((181, 164, 184), (17, 12, 31), (58, 38, 85), (197, 124, 255))
}
CREATURE_ZONES = {
    "head": (0, 0, 32, 16), "body": (40, 0, 24, 16),
    "left_arm": (72, 0, 16, 16), "right_arm": (92, 0, 16, 16),
    "left_leg": (0, 36, 16, 16), "right_leg": (20, 36, 16, 16),
    "horns": (44, 40, 18, 8), "left_wing": (72, 40, 18, 8),
    "right_wing": (92, 40, 18, 8), "tail": (0, 64, 8, 12),
    "shell": (12, 64, 26, 12), "fin": (40, 64, 10, 10),
    "crest": (56, 64, 18, 10), "spore_cap": (76, 64, 44, 16)
}
NPC_ZONES = {
    "head": (0, 0, 32, 16), "body": (40, 0, 24, 16),
    "left_arm": (72, 0, 16, 16), "right_arm": (92, 0, 16, 16),
    "left_leg": (0, 36, 16, 16), "right_leg": (20, 36, 16, 16),
    "hood": (76, 32, 40, 16), "mantle": (0, 88, 36, 14),
    "robe": (40, 88, 32, 24), "apron": (40, 64, 18, 12),
    "shoulders": (76, 64, 24, 12), "satchel": (104, 80, 16, 12),
    "crown": (0, 112, 32, 12), "beard": (38, 112, 20, 8),
    "staff": (64, 112, 20, 14)
}

def shift(color, amount):
    return tuple(max(0, min(255, channel + amount)) for channel in color)

def mix(a, b, ratio):
    return tuple(int(a[i] * (1.0 - ratio) + b[i] * ratio) for i in range(3))

def stable_seed(*parts):
    value = "|".join(str(part) for part in parts).encode("utf-8")
    return int(hashlib.sha256(value).hexdigest()[:12], 16)

def variant_palette(palette, variant_index, seed):
    skin, dark, cloth, accent = palette
    rng = random.Random(seed)
    if variant_index == 1:
        cloth = shift(cloth, 17)
        accent = shift(accent, -13)
    elif variant_index == 2:
        skin = mix(skin, accent, 0.16)
        dark = shift(dark, 13)
        cloth = mix(cloth, dark, 0.18)
    elif variant_index == 3:
        skin = shift(skin, -12)
        cloth = mix(cloth, accent, 0.2)
        accent = shift(accent, 24)
    jitter = rng.choice((-5, -2, 2, 5))
    return shift(skin, jitter), dark, shift(cloth, -jitter), accent

def paint_panel(image, box, base, dark, light, accent, seed, material):
    x, y, width, height = box
    rng = random.Random(seed)
    draw = ImageDraw.Draw(image)
    draw.rectangle((x, y, x + width - 1, y + height - 1), fill=base + (255,))
    for py in range(y, y + height):
        band = int((py - y) / max(1, height - 1) * 13)
        for px in range(x, x + width):
            noise = rng.randrange(-7, 8)
            shade = -band // 2 + noise
            image.putpixel((px, py), shift(base, shade) + (255,))
    draw.rectangle((x, y, x + width - 1, y + height - 1), outline=dark + (255,))
    if width > 3 and height > 3:
        draw.line((x + 1, y + 1, x + width - 2, y + 1), fill=light + (255,), width=1)
        draw.line((x + 1, y + 1, x + 1, y + height - 2), fill=shift(light, -12) + (255,), width=1)
        draw.line((x + 2, y + height - 2, x + width - 2, y + height - 2), fill=dark + (255,), width=1)
    if material in ("crystal", "dimensional", "radiant", "resonance"):
        for _ in range(max(2, width // 5)):
            px = rng.randrange(x + 1, x + max(2, width - 1))
            py = rng.randrange(y + 1, y + max(2, height - 1))
            draw.line((px, py, min(x + width - 2, px + 3), max(y + 1, py - 3)),
                      fill=accent + (255,), width=1)
            draw.point((px, py), fill=(245, 250, 255, 255))
    elif material in ("metallic", "armor", "smith"):
        for px in (x + 3, x + width - 4):
            if px < x + width - 1:
                draw.ellipse((px - 1, y + 3, px + 1, y + 5), fill=dark + (255,),
                             outline=light + (255,))
        for py in range(y + 5, y + height - 2, 6):
            draw.line((x + 3, py, x + width - 4, py), fill=shift(base, 17) + (255,), width=1)
    elif material in ("fungal", "verdant", "living"):
        for _ in range(max(2, width // 7)):
            px = rng.randrange(x + 2, x + max(3, width - 2))
            py = rng.randrange(y + 2, y + max(3, height - 2))
            draw.line((px, py, px + 2, py - 3, px + 5, py - 4),
                      fill=shift(accent, -24) + (255,), width=1)
            draw.ellipse((px + 3, py - 5, px + 6, py - 2), fill=accent + (255,))
    elif material in ("aquatic", "aerial"):
        for py in range(y + 4, y + height - 2, 5):
            draw.arc((x + 1, py - 3, x + width - 2, py + 4), 190, 345,
                     fill=accent + (255,), width=1)
    elif material in ("draconic", "cinerary"):
        for row, py in enumerate(range(y + 3, y + height - 2, 4)):
            offset = 2 if row % 2 else 0
            for px in range(x + 2 + offset, x + width - 2, 5):
                draw.arc((px - 2, py - 2, px + 3, py + 3), 190, 350,
                         fill=shift(accent, -20) + (255,), width=1)
    elif material in ("fabric", "cloth"):
        for py in range(y + 3, y + height - 2, 4):
            draw.line((x + 2, py, x + width - 3, py), fill=shift(base, 17) + (255,), width=1)
        for px in range(x + 4, x + width - 2, 6):
            draw.line((px, y + 2, px, y + height - 3), fill=shift(base, -13) + (255,), width=1)
    else:
        for _ in range(max(3, width * height // 35)):
            px = rng.randrange(x + 1, x + width - 1)
            py = rng.randrange(y + 1, y + height - 1)
            draw.point((px, py), fill=shift(base, rng.choice((-24, -12, 16, 27))) + (255,))

def draw_face(image, skin, dark, accent, seed):
    draw = ImageDraw.Draw(image)
    x, y = 8, 8
    draw.rectangle((x, y, x + 7, y + 7), fill=skin + (255,))
    draw.line((x, y, x + 7, y), fill=shift(skin, 25) + (255,))
    draw.line((x, y + 7, x + 7, y + 7), fill=shift(skin, -28) + (255,))
    eye_color = (23, 22, 31)
    draw.point((x + 2, y + 3), fill=eye_color + (255,))
    draw.point((x + 5, y + 3), fill=eye_color + (255,))
    draw.point((x + 2, y + 3), fill=accent + (255,))
    draw.point((x + 5, y + 3), fill=accent + (255,))
    draw.line((x + 3, y + 5, x + 4, y + 6), fill=shift(skin, -38) + (255,))
    draw.line((x + 2, y + 7, x + 5, y + 7), fill=dark + (255,))
    rng = random.Random(seed)
    if rng.random() > 0.35:
        draw.line((x + 1, y + 2, x + 5, y + 1), fill=accent + (255,), width=1)
        draw.line((x + 10, y + 1, x + 14, y + 2), fill=accent + (255,), width=1)

def make_atlas(kind, identifier, variant, material, variant_index):
    seed = stable_seed(kind, identifier, variant)
    palette = CREATURE_PALETTES.get(material, CREATURE_PALETTES["spiritual"]) if kind == "creature" else NPC_PALETTES.get(identifier, NPC_PALETTES["frontier_guard"])
    skin, dark, cloth, accent = variant_palette(palette, variant_index, seed)
    image = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    zones = CREATURE_ZONES if kind == "creature" else NPC_ZONES
    for index, (name, box) in enumerate(zones.items()):
        if name == "head":
            base, surface = skin, material
        elif name in ("body", "left_arm", "right_arm", "left_leg", "right_leg"):
            base, surface = cloth, "armor" if kind == "creature" else "fabric"
        elif name in ("horns", "crest", "tail", "shell", "fin", "spore_cap", "left_wing", "right_wing"):
            base, surface = mix(cloth, accent, 0.48), material
        elif name in ("hood", "mantle", "robe", "apron", "shoulders", "satchel", "crown", "beard", "staff"):
            base, surface = mix(cloth, dark, 0.15), "fabric" if name in ("robe", "mantle") else "armor"
        else:
            base, surface = cloth, material
        paint_panel(image, box, base, dark, shift(base, 28), accent,
                    seed + index * 7919, surface)
    draw_face(image, skin, dark, accent, seed)
    draw = ImageDraw.Draw(image)
    if kind == "creature":
        for x, y in ((3, 22), (26, 25), (13, 56), (34, 78), (116, 52), (86, 93)):
            draw.point((x, y), fill=accent + (255,))
        if material in ("crystal", "dimensional", "radiant", "resonance"):
            for x, y in ((30, 20), (68, 31), (101, 22), (29, 78), (91, 91)):
                draw.polygon(((x, y - 3), (x + 3, y), (x, y + 4), (x - 2, y)),
                             fill=accent + (255,))
        elif material in ("draconic", "cinerary"):
            for x, y in ((29, 20), (67, 22), (103, 21), (30, 82), (110, 85)):
                draw.arc((x - 4, y - 3, x + 4, y + 5), 190, 345, fill=accent + (255,), width=2)
    else:
        draw.line((21, 31, 27, 35, 33, 31), fill=accent + (255,), width=2)
        draw.line((44, 20, 57, 20), fill=shift(accent, 24) + (255,), width=1)
        if identifier in ("crimson_curse_regent", "void_crowned"):
            draw.polygon(((14, 18), (16, 13), (18, 18), (20, 13), (22, 18)),
                         fill=accent + (255,))
        if identifier in ("cinder_smith", "frontier_guard"):
            draw.line((46, 9, 58, 9), fill=shift(accent, 24) + (255,), width=2)
    return image

def apply_visual_overhaul(pack_dir, mod_resources, archive, catalog_root):
    pack_dir = Path(pack_dir)
    mod_resources = Path(mod_resources)
    catalog_root = Path(catalog_root)
    creature_catalog = json.loads((catalog_root / "creatures.json").read_text(encoding="utf-8"))
    npc_count = 0
    creature_count = 0
    texture_root = pack_dir / "assets" / "originalverse" / "textures" / "entity"
    mod_texture_root = mod_resources / "assets" / "originalverse" / "textures" / "entity"

    for entry in creature_catalog:
        identifier = entry["id"]
        material = entry["type"]
        image = make_atlas("creature", identifier, "primary", material, 0)
        target = texture_root / "creature" / (identifier + ".png")
        target.parent.mkdir(parents=True, exist_ok=True)
        image.save(target, "PNG", optimize=True)
        mod_target = mod_texture_root / "creature" / target.name
        mod_target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(target, mod_target)
        creature_count += 1

    for archetype, variants in NPC_ARCHETYPES.items():
        material = "spiritual"
        if "smith" in archetype or "guard" in archetype or "regent" in archetype:
            material = "metallic"
        elif "forest" in archetype or "beast" in archetype:
            material = "verdant"
        elif "tide" in archetype:
            material = "aquatic"
        elif "crystal" in archetype:
            material = "crystal"
        elif "rift" in archetype or "void" in archetype:
            material = "dimensional"
        elif "storm" in archetype or "astral" in archetype:
            material = "aerial"
        for variant_index, variant in enumerate(variants):
            image = make_atlas("npc", archetype, variant, material, variant_index)
            filename = archetype + "_" + variant + ".png"
            target = texture_root / "npc" / filename
            target.parent.mkdir(parents=True, exist_ok=True)
            image.save(target, "PNG", optimize=True)
            mod_target = mod_texture_root / "npc" / filename
            mod_target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(target, mod_target)
            npc_count += 1

    manifest = {
        "name": "OriginalVerse Visual Atlas",
        "version": 1,
        "texture_size": [128, 128],
        "npc_atlases": npc_count,
        "creature_atlases": creature_count,
        "npc_uv_regions": NPC_ZONES,
        "creature_uv_regions": CREATURE_ZONES,
        "notes": [
            "Original procedural high-resolution UV atlases; no third-party textures are included.",
            "NPC and creature base rigs use archetype-specific visible geometry and animation.",
            "Player and hybrid skins retain the existing 64x64 format in this milestone."
        ]
    }
    (pack_dir / "visual_manifest.json").write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    archive = Path(archive)
    archive.parent.mkdir(parents=True, exist_ok=True)
    if archive.exists():
        archive.unlink()
    with zipfile.ZipFile(archive, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as output:
        for file in sorted(pack_dir.rglob("*")):
            if file.is_file():
                output.write(file, file.relative_to(pack_dir).as_posix())
    print("Visual overhaul generated %d NPC and %d creature 128x128 atlases" % (npc_count, creature_count))

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--pack-dir", required=True)
    parser.add_argument("--mod-resources", required=True)
    parser.add_argument("--archive", required=True)
    parser.add_argument("--catalog-dir", required=True)
    args = parser.parse_args()
    apply_visual_overhaul(args.pack_dir, args.mod_resources, args.archive, args.catalog_dir)

if __name__ == "__main__":
    main()
