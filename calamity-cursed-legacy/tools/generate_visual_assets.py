from __future__ import annotations

import hashlib
import json
import math
import random
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parents[1]
ATLAS_DIR = ROOT / "visual-source" / "atlases"
PREVIEW_DIR = ROOT / "build" / "visual-preview"

WEAPON_IDS = [
    "katana", "tanto", "scepter", "glaive_staff", "glock", "bow",
    "inverted_spear_of_heaven", "dual_pistols", "mei_meis_axe", "rapier",
    "kamutoke", "cataclysmic_chain", "playful_cloud",
    "chain_of_a_thousand_miles", "soul_split_katana", "inventory_curse",
]

BOSSES = [
    ("hanami", (16, 34, 31), (91, 147, 94), (49, 112, 72), (151, 201, 117), (222, 187, 109)),
    ("jogo", (48, 20, 23), (158, 54, 36), (95, 36, 33), (239, 112, 49), (255, 205, 105)),
    ("naoya_zenin", (19, 27, 46), (77, 105, 143), (56, 68, 92), (190, 206, 221), (104, 205, 235)),
    ("ogi_zenin", (39, 30, 28), (119, 77, 58), (70, 48, 43), (205, 157, 119), (221, 91, 81)),
    ("choso", (33, 19, 32), (112, 42, 72), (48, 33, 52), (219, 174, 174), (211, 49, 81)),
    ("toji_fushiguro", (17, 28, 36), (60, 105, 97), (37, 49, 58), (180, 197, 177), (111, 210, 185)),
    ("mammoth_curse", (35, 34, 27), (119, 103, 67), (67, 62, 47), (202, 177, 117), (229, 203, 139)),
    ("reaper_mantis", (15, 34, 31), (65, 127, 94), (33, 69, 59), (151, 206, 143), (220, 232, 132)),
    ("spider_mother", (36, 22, 42), (112, 68, 112), (65, 43, 73), (207, 174, 205), (238, 126, 183)),
    ("frost_sovereign", (16, 35, 55), (66, 126, 164), (35, 74, 110), (179, 224, 241), (116, 224, 255)),
    ("giant_centipede", (37, 23, 31), (126, 58, 68), (75, 34, 48), (204, 114, 114), (255, 185, 112)),
    ("ditch_crawler", (19, 37, 34), (70, 108, 68), (39, 63, 52), (162, 190, 103), (205, 221, 107)),
]

ACCENTS = [
    (67, 198, 232), (157, 111, 238), (81, 206, 160), (238, 171, 83),
    (232, 91, 111), (112, 171, 245), (202, 208, 225), (133, 211, 126),
]


def rgba(color, alpha=255):
    return (*color, alpha)


def blend(a, b, t):
    return tuple(round(a[i] * (1 - t) + b[i] * t) for i in range(3))


def gradient(size, top, bottom, seed=0):
    width, height = size
    image = Image.new("RGBA", size, (0, 0, 0, 255))
    draw = ImageDraw.Draw(image)
    for y in range(height):
        t = y / max(1, height - 1)
        color = blend(top, bottom, t)
        draw.line((0, y, width, y), fill=rgba(color))
    rng = random.Random(seed)
    for _ in range(max(8, width * height // 900)):
        x = rng.randrange(width)
        y = rng.randrange(height)
        shade = rng.choice((18, 26, 38, 48))
        image.putpixel((x, y), (shade, shade + 4, shade + 9, 255))
    return image


def draw_border(draw, size, accent, inset=2):
    w, h = size
    draw.rounded_rectangle((inset, inset, w - inset - 1, h - inset - 1),
                           radius=5, outline=(52, 76, 102, 255), width=1)
    draw.line((inset + 4, inset + 2, inset + 24, inset + 2), fill=rgba(accent), width=2)
    draw.line((inset + 2, inset + 4, inset + 2, inset + 23), fill=rgba(accent), width=2)
    draw.line((w - inset - 5, h - inset - 3, w - inset - 25, h - inset - 3),
              fill=rgba(accent), width=2)
    draw.line((w - inset - 3, h - inset - 5, w - inset - 3, h - inset - 24),
              fill=rgba(accent), width=2)


def make_boss_portrait(index, spec):
    name, bg_top, bg_bottom, body, light, accent = spec
    image = gradient((64, 64), bg_top, bg_bottom, index * 73 + 19)
    d = ImageDraw.Draw(image)
    rng = random.Random(index * 911 + 27)

    # A distinct supernatural dossier frame and a low-lit halo.
    d.ellipse((8, 4, 56, 52), fill=rgba(blend(bg_top, accent, 0.15)))
    d.ellipse((13, 9, 51, 47), outline=rgba(accent, 115), width=1)
    for _ in range(13):
        x, y = rng.randrange(4, 60), rng.randrange(5, 55)
        d.point((x, y), fill=rgba(blend(light, bg_top, 0.55), 170))

    # Shoulder silhouette.
    d.polygon([(4, 63), (8, 49), (19, 43), (45, 43), (57, 50), (62, 63)],
              fill=rgba(blend(body, (8, 12, 20), 0.45)))
    d.polygon([(14, 61), (18, 48), (31, 44), (46, 49), (52, 63)],
              fill=rgba(body))
    d.line((17, 52, 28, 48, 39, 49, 49, 55), fill=rgba(light, 190), width=2)

    if index == 0:  # Hanami — bark mask, branch antlers and living leaves.
        d.line((23, 22, 14, 8, 10, 5), fill=rgba(light), width=4)
        d.line((41, 21, 51, 8, 56, 6), fill=rgba(light), width=4)
        d.line((16, 14, 8, 13), fill=rgba(accent), width=3)
        d.line((49, 14, 57, 12), fill=rgba(accent), width=3)
        for x, y in ((7, 7), (53, 5), (12, 16), (51, 17)):
            d.ellipse((x - 3, y - 2, x + 3, y + 2), fill=rgba((102, 190, 113)))
        d.ellipse((18, 13, 46, 46), fill=rgba(body), outline=rgba(light), width=2)
        d.polygon([(27, 18), (36, 20), (40, 30), (34, 41), (24, 38), (21, 28)],
                  fill=rgba(blend(body, light, 0.35)))
        d.ellipse((23, 27, 29, 31), fill=rgba(accent))
        d.ellipse((36, 27, 42, 31), fill=rgba(accent))
        d.line((32, 31, 31, 39), fill=rgba((30, 67, 51)), width=2)
        for x, y in ((18, 40), (44, 39), (27, 45)):
            d.ellipse((x, y, x + 4, y + 5), fill=rgba((114, 183, 104)))
    elif index == 1:  # Jogo — volcanic crown and a single burning eye.
        d.polygon([(17, 25), (12, 15), (18, 17), (19, 5), (27, 16), (34, 3),
                   (38, 17), (49, 8), (46, 26)], fill=rgba(accent))
        d.ellipse((18, 15, 46, 47), fill=rgba(body), outline=rgba(light), width=2)
        d.ellipse((25, 25, 40, 33), fill=rgba((23, 16, 20)))
        d.ellipse((29, 27, 37, 31), fill=rgba((255, 224, 116)))
        d.line((31, 34, 35, 41), fill=rgba((46, 25, 25)), width=2)
        for x, y in ((15, 12), (46, 15), (22, 8), (40, 6)):
            d.polygon([(x, y + 5), (x + 3, y), (x + 4, y + 7)], fill=rgba((255, 169, 70)))
    elif index == 2:  # Naoya — swept silver hair and a precise, cold gaze.
        d.ellipse((17, 16, 47, 48), fill=rgba((211, 189, 174)), outline=rgba(light), width=1)
        d.polygon([(15, 28), (16, 13), (28, 7), (45, 11), (51, 24),
                   (42, 20), (34, 16), (26, 22), (20, 34)], fill=rgba(light))
        d.line((22, 30, 29, 29), fill=rgba((34, 41, 59)), width=2)
        d.line((36, 29, 43, 28), fill=rgba((34, 41, 59)), width=2)
        d.point((26, 30), fill=rgba(accent))
        d.point((39, 29), fill=rgba(accent))
        d.line((29, 39, 37, 39), fill=rgba((111, 61, 68)), width=2)
        d.line((23, 18, 8, 27), fill=rgba(light), width=3)
    elif index == 3:  # Ogi — aged warrior, scar and dark moustache.
        d.ellipse((17, 15, 47, 49), fill=rgba((169, 119, 91)), outline=rgba(light), width=1)
        d.polygon([(17, 24), (18, 13), (28, 8), (43, 13), (48, 27),
                   (39, 21), (27, 20)], fill=rgba((58, 43, 39)))
        d.line((21, 30, 29, 28), fill=rgba((37, 29, 31)), width=2)
        d.line((36, 28, 43, 30), fill=rgba((37, 29, 31)), width=2)
        d.line((32, 29, 29, 38, 36, 39), fill=rgba(accent), width=2)
        d.polygon([(23, 39), (31, 37), (39, 40), (35, 44), (27, 44)],
                  fill=rgba((53, 33, 34)))
        d.line((20, 25, 28, 39), fill=rgba((119, 39, 49)), width=2)
    elif index == 4:  # Choso — blood markings and tied-back dark hair.
        d.polygon([(17, 24), (15, 13), (26, 7), (43, 12), (49, 26),
                   (44, 42), (18, 41)], fill=rgba((28, 24, 36)))
        d.ellipse((19, 17, 45, 47), fill=rgba((216, 174, 158)), outline=rgba(light), width=1)
        d.line((19, 29, 28, 29), fill=rgba((40, 31, 43)), width=2)
        d.line((36, 29, 44, 29), fill=rgba((40, 31, 43)), width=2)
        d.line((25, 25, 29, 31, 25, 37), fill=rgba(accent), width=3)
        d.line((40, 25, 37, 31, 41, 37), fill=rgba(accent), width=3)
        d.line((32, 34, 32, 42), fill=rgba((130, 41, 65)), width=2)
        d.line((18, 14, 8, 4), fill=rgba((35, 25, 39)), width=4)
    elif index == 5:  # Toji — angular hair, scar and battle-worn features.
        d.polygon([(16, 29), (12, 13), (24, 16), (28, 7), (34, 17),
                   (46, 10), (50, 29), (44, 42), (18, 43)], fill=rgba((22, 31, 38)))
        d.ellipse((19, 19, 45, 47), fill=rgba((190, 160, 133)), outline=rgba(light), width=1)
        d.line((21, 30, 29, 30), fill=rgba((28, 34, 39)), width=2)
        d.line((36, 30, 43, 30), fill=rgba((28, 34, 39)), width=2)
        d.line((41, 31, 35, 40, 42, 43), fill=rgba(accent), width=2)
        d.line((25, 38, 31, 40), fill=rgba((91, 48, 54)), width=2)
        d.polygon([(16, 19), (8, 10), (20, 14)], fill=rgba((23, 34, 42)))
    elif index == 6:  # Mammoth curse — tusks, trunk and a heavy brow.
        d.ellipse((12, 14, 52, 51), fill=rgba(body), outline=rgba(light), width=2)
        d.polygon([(18, 22), (8, 12), (13, 34), (21, 37)], fill=rgba(light))
        d.polygon([(46, 22), (56, 12), (51, 34), (43, 37)], fill=rgba(light))
        d.polygon([(27, 32), (39, 33), (42, 49), (34, 55), (28, 46)],
                  fill=rgba(blend(body, light, 0.35)))
        d.ellipse((21, 27, 28, 34), fill=rgba(accent))
        d.ellipse((39, 27, 46, 34), fill=rgba(accent))
        d.line((23, 19, 44, 19), fill=rgba((43, 37, 30)), width=4)
        d.line((31, 44, 39, 44), fill=rgba((55, 44, 34)), width=2)
    elif index == 7:  # Reaper mantis — shell, compound eyes and scythe arms.
        d.polygon([(18, 18), (30, 9), (45, 18), (43, 44), (31, 53), (18, 41)],
                  fill=rgba(body), outline=rgba(light))
        d.ellipse((20, 21, 29, 31), fill=rgba(accent))
        d.ellipse((36, 21, 45, 31), fill=rgba(accent))
        d.line((22, 41, 7, 28, 5, 15), fill=rgba(light), width=4)
        d.line((43, 41, 57, 27, 59, 14), fill=rgba(light), width=4)
        d.line((26, 34, 37, 34), fill=rgba((21, 48, 43)), width=3)
        d.line((26, 15, 22, 5), fill=rgba(accent), width=2)
        d.line((39, 15, 44, 5), fill=rgba(accent), width=2)
    elif index == 8:  # Spider mother — multiple eyes and fine web lines.
        d.polygon([(16, 21), (23, 10), (41, 10), (49, 22), (45, 45),
                   (32, 53), (19, 44)], fill=rgba(body), outline=rgba(light), width=2)
        for x, y in ((23, 25), (31, 21), (39, 25), (26, 31), (36, 31)):
            d.ellipse((x - 2, y - 2, x + 2, y + 2), fill=rgba(accent))
        d.line((18, 31, 7, 20, 5, 9), fill=rgba(light), width=2)
        d.line((46, 31, 57, 20, 59, 9), fill=rgba(light), width=2)
        d.line((18, 41, 7, 49, 5, 58), fill=rgba(light), width=2)
        d.line((46, 41, 57, 49, 59, 58), fill=rgba(light), width=2)
        for a in range(0, 360, 45):
            x = 32 + int(20 * math.cos(math.radians(a)))
            y = 31 + int(20 * math.sin(math.radians(a)))
            d.line((32, 31, x, y), fill=rgba(accent, 120), width=1)
    elif index == 9:  # Frost sovereign — crystalline crown and ice mask.
        d.polygon([(15, 26), (11, 9), (22, 17), (28, 3), (34, 17),
                   (47, 7), (49, 27)], fill=rgba(accent))
        d.polygon([(18, 21), (45, 21), (43, 46), (32, 53), (20, 45)],
                  fill=rgba(body), outline=rgba(light), width=2)
        d.polygon([(22, 28), (31, 23), (41, 29), (39, 39), (31, 45), (23, 38)],
                  fill=rgba((171, 222, 237)))
        d.line((23, 33, 29, 32), fill=rgba((25, 75, 110)), width=2)
        d.line((35, 32, 41, 33), fill=rgba((25, 75, 110)), width=2)
        d.line((29, 40, 35, 40), fill=rgba((73, 148, 181)), width=2)
    elif index == 10:  # Giant centipede — plated head and mandibles.
        d.ellipse((12, 16, 52, 49), fill=rgba(body), outline=rgba(light), width=2)
        for y in (18, 26, 34, 42):
            d.arc((16, y, 48, y + 12), 0, 180, fill=rgba(accent), width=2)
        d.ellipse((20, 25, 29, 34), fill=rgba((255, 203, 122)))
        d.ellipse((36, 25, 45, 34), fill=rgba((255, 203, 122)))
        d.line((24, 42, 15, 54, 8, 57), fill=rgba(light), width=3)
        d.line((40, 42, 49, 54, 56, 57), fill=rgba(light), width=3)
        d.polygon([(26, 37), (32, 42), (38, 37)], fill=rgba((32, 21, 31)))
    else:  # Ditch crawler — asymmetrical slime, tendrils and a luminous eye.
        d.polygon([(15, 23), (22, 12), (38, 14), (50, 26), (44, 49),
                   (31, 54), (17, 43)], fill=rgba(body), outline=rgba(light), width=2)
        d.line((18, 35, 7, 42, 4, 55), fill=rgba(light), width=4)
        d.line((45, 34, 56, 41, 60, 54), fill=rgba(light), width=4)
        d.ellipse((25, 25, 43, 38), fill=rgba((15, 34, 28)))
        d.ellipse((30, 28, 40, 35), fill=rgba(accent))
        d.point((35, 31), fill=rgba((236, 255, 174)))
        d.line((23, 43, 39, 45), fill=rgba((24, 43, 31)), width=2)

    # Common portrait finish keeps the face legible at 64px.
    d.line((4, 58, 16, 58), fill=rgba(accent), width=1)
    d.line((48, 58, 60, 58), fill=rgba(accent), width=1)
    d.rectangle((0, 0, 63, 63), outline=rgba((8, 12, 21)), width=2)
    return image


def make_icon(index):
    image = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(image)
    group = min(7, index // 8)
    accent = ACCENTS[group]
    deep = blend(accent, (8, 13, 25), 0.72)
    d.ellipse((2, 2, 29, 29), fill=rgba((13, 21, 35)), outline=rgba(blend(accent, (48, 66, 91), 0.35)), width=1)
    d.ellipse((5, 5, 26, 26), outline=rgba(accent, 150), width=1)
    kind = index % 12

    if kind == 0:  # diamond
        d.polygon([(16, 7), (24, 16), (16, 25), (8, 16)], fill=rgba(accent), outline=rgba((224, 239, 255)))
        d.line((16, 9, 16, 23), fill=rgba((255, 255, 255), 175), width=1)
    elif kind == 1:  # flame
        d.polygon([(16, 5), (21, 13), (25, 17), (22, 25), (16, 28), (9, 24), (7, 18),
                   (12, 14), (13, 9), (16, 14)], fill=rgba(accent))
        d.polygon([(16, 15), (20, 20), (16, 25), (12, 21)], fill=rgba((244, 229, 174)))
    elif kind == 2:  # shield
        d.polygon([(8, 8), (16, 5), (24, 8), (23, 19), (16, 27), (9, 19)],
                  fill=rgba(accent), outline=rgba((230, 241, 255)))
        d.line((16, 9, 16, 23), fill=rgba(deep), width=2)
    elif kind == 3:  # eye
        d.polygon([(5, 16), (10, 10), (16, 8), (22, 10), (27, 16),
                   (22, 22), (16, 24), (10, 22)], fill=rgba(accent))
        d.ellipse((12, 12, 20, 20), fill=rgba((12, 22, 35)))
        d.ellipse((14, 14, 18, 18), fill=rgba((236, 245, 255)))
    elif kind == 4:  # starburst
        points = []
        for n in range(16):
            radius = 11 if n % 2 == 0 else 5
            angle = -math.pi / 2 + n * math.pi / 8
            points.append((16 + math.cos(angle) * radius, 16 + math.sin(angle) * radius))
        d.polygon(points, fill=rgba(accent), outline=rgba((236, 242, 255)))
    elif kind == 5:  # blade
        d.polygon([(17, 5), (22, 11), (14, 22), (11, 27), (10, 20)],
                  fill=rgba((221, 233, 246)), outline=rgba(accent))
        d.line((8, 21, 17, 15), fill=rgba(accent), width=2)
    elif kind == 6:  # skull mark
        d.ellipse((9, 7, 23, 22), fill=rgba(accent))
        d.rectangle((12, 18, 20, 25), fill=rgba(accent))
        d.ellipse((11, 13, 14, 16), fill=rgba((14, 21, 34)))
        d.ellipse((18, 13, 21, 16), fill=rgba((14, 21, 34)))
        d.line((14, 22, 14, 25), fill=rgba((14, 21, 34)), width=1)
        d.line((18, 22, 18, 25), fill=rgba((14, 21, 34)), width=1)
    elif kind == 7:  # lightning
        d.polygon([(18, 4), (8, 18), (15, 18), (12, 28), (25, 12), (18, 12)],
                  fill=rgba(accent), outline=rgba((245, 248, 255)))
    elif kind == 8:  # heart / core
        d.polygon([(16, 26), (6, 16), (7, 10), (12, 8), (16, 12),
                   (20, 8), (25, 10), (26, 16)], fill=rgba(accent))
        d.line((11, 11, 16, 16, 21, 11), fill=rgba((255, 238, 244), 180), width=1)
    elif kind == 9:  # orbit / domain
        d.ellipse((7, 7, 25, 25), outline=rgba(accent), width=3)
        d.ellipse((12, 12, 20, 20), fill=rgba((236, 245, 255)))
        d.line((5, 25, 27, 7), fill=rgba(accent), width=1)
    elif kind == 10:  # claw
        for x in (8, 14, 20):
            d.line((x, 25, x + 3, 11, x + 6, 7), fill=rgba(accent), width=3)
        d.line((8, 25, 23, 27), fill=rgba((222, 236, 250)), width=2)
    else:  # wave / barrier
        d.arc((6, 7, 26, 25), 190, 350, fill=rgba(accent), width=3)
        d.arc((9, 11, 23, 29), 190, 350, fill=rgba((222, 238, 250)), width=2)
        d.line((6, 18, 26, 18), fill=rgba(accent), width=1)

    d.point((8, 8), fill=rgba((255, 255, 255), 150))
    return image


def make_weapon(index, weapon_id):
    image = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(image)
    palettes = [
        ((173, 218, 237), (66, 185, 222)), ((220, 231, 242), (204, 91, 111)),
        ((123, 204, 241), (186, 138, 255)), ((199, 226, 247), (84, 201, 235)),
        ((116, 139, 164), (70, 196, 226)), ((191, 151, 93), (112, 194, 221)),
        ((223, 211, 160), (102, 202, 230)), ((145, 153, 185), (173, 113, 239)),
        ((208, 220, 232), (233, 174, 90)), ((224, 235, 247), (104, 203, 242)),
        ((236, 197, 103), (255, 230, 117)), ((174, 192, 211), (231, 83, 104)),
        ((177, 126, 82), (242, 203, 134)), ((180, 202, 224), (89, 181, 224)),
        ((220, 230, 242), (235, 78, 105)), ((148, 118, 205), (223, 83, 185)),
    ]
    metal, accent = palettes[index]
    d.ellipse((5, 5, 59, 59), fill=(8, 13, 24, 225), outline=(48, 67, 92, 255), width=2)
    d.ellipse((9, 9, 55, 55), outline=rgba(accent, 115), width=1)

    if weapon_id in ("glock", "dual_pistols"):
        for offset in ((0, 0), (11, -7) if weapon_id == "dual_pistols" else (0, 0)):
            ox, oy = offset
            d.polygon([(16 + ox, 17 + oy), (43 + ox, 17 + oy), (47 + ox, 23 + oy),
                       (35 + ox, 26 + oy), (33 + ox, 43 + oy), (22 + ox, 43 + oy),
                       (22 + ox, 28 + oy), (15 + ox, 25 + oy)], fill=rgba(metal), outline=rgba(accent))
            d.rectangle((24 + ox, 26 + oy, 30 + ox, 40 + oy), fill=(35, 44, 58, 255))
            d.line((18 + ox, 19 + oy, 42 + ox, 19 + oy), fill=rgba((246, 249, 255)), width=2)
    elif weapon_id == "bow":
        d.arc((11, 7, 51, 57), 275, 85, fill=rgba(metal), width=5)
        d.line((19, 12, 45, 52), fill=rgba(accent), width=2)
        d.line((17, 32, 48, 32), fill=rgba((226, 235, 246)), width=2)
        d.polygon([(48, 32), (41, 28), (41, 36)], fill=rgba(accent))
    elif weapon_id in ("cataclysmic_chain", "chain_of_a_thousand_miles"):
        d.line((12, 51, 50, 13), fill=(24, 30, 44, 255), width=7)
        for n in range(6):
            x, y = 9 + n * 7, 46 - n * 7
            d.ellipse((x, y, x + 11, y + 7), outline=rgba(metal), width=3)
        if weapon_id == "cataclysmic_chain":
            d.polygon([(45, 10), (56, 5), (53, 18), (48, 15)], fill=rgba(accent))
    elif weapon_id == "inventory_curse":
        d.ellipse((17, 13, 47, 43), fill=rgba(accent), outline=rgba(metal), width=3)
        d.polygon([(31, 8), (37, 20), (31, 26), (24, 18)], fill=rgba((239, 236, 255)))
        d.arc((11, 11, 53, 53), 20, 315, fill=rgba(metal), width=3)
        d.point((32, 32), fill=rgba((255, 255, 255)))
    elif weapon_id == "kamutoke":
        d.line((31, 55, 31, 13), fill=(83, 62, 37, 255), width=6)
        d.ellipse((19, 5, 43, 28), fill=rgba(metal), outline=rgba(accent), width=2)
        d.line((29, 12, 18, 27, 30, 31, 21, 42, 37, 46), fill=rgba(accent), width=4)
        d.point((32, 13), fill=rgba((255, 255, 255)))
    elif weapon_id == "playful_cloud":
        d.line((17, 48, 47, 16), fill=rgba((104, 69, 45)), width=8)
        d.line((17, 48, 47, 16), fill=rgba(metal), width=4)
        for x, y in ((17, 48), (29, 36), (41, 23)):
            d.ellipse((x - 5, y - 5, x + 5, y + 5), outline=rgba(accent), width=3)
    elif weapon_id == "mei_meis_axe":
        d.line((22, 53, 43, 13), fill=(108, 73, 45, 255), width=5)
        d.polygon([(28, 25), (38, 5), (55, 9), (49, 29), (38, 32)], fill=rgba(metal), outline=rgba(accent))
        d.line((38, 9, 47, 25), fill=rgba((248, 249, 255)), width=2)
    else:
        # Blade / spear / rapier family, with individual silhouettes and fittings.
        if weapon_id == "scepter":
            d.line((31, 55, 31, 15), fill=(125, 91, 58, 255), width=5)
            d.polygon([(31, 5), (42, 17), (31, 27), (20, 17)], fill=rgba(accent), outline=rgba(metal))
            d.ellipse((27, 11, 35, 19), fill=rgba((246, 248, 255)))
        elif weapon_id == "glaive_staff":
            d.line((31, 57, 31, 11), fill=rgba((127, 90, 60)), width=5)
            d.polygon([(31, 4), (42, 16), (31, 24), (20, 16)], fill=rgba(metal), outline=rgba(accent))
            d.polygon([(31, 5), (34, 15), (31, 21), (28, 15)], fill=rgba(accent))
        elif weapon_id == "inverted_spear_of_heaven":
            d.line((31, 55, 31, 9), fill=rgba((146, 112, 72)), width=4)
            d.polygon([(31, 3), (38, 15), (31, 25), (24, 15)], fill=rgba(metal), outline=rgba(accent))
            d.line((31, 10, 31, 22), fill=rgba((255, 255, 255)), width=2)
        elif weapon_id == "tanto":
            d.line((19, 43, 44, 15), fill=rgba(metal), width=6)
            d.polygon([(44, 15), (54, 6), (49, 20)], fill=rgba((245, 249, 255)))
            d.line((13, 42, 25, 53), fill=rgba(accent), width=5)
        else:
            d.line((17, 49, 47, 12), fill=(23, 30, 43, 255), width=8)
            d.line((19, 47, 46, 13), fill=rgba(metal), width=4)
            d.line((21, 44, 43, 15), fill=rgba((248, 251, 255), 210), width=1)
            d.line((12, 39, 27, 51), fill=rgba(accent), width=4)
            d.line((17, 34, 30, 45), fill=rgba(metal), width=2)
            if weapon_id == "rapier":
                d.ellipse((9, 34, 25, 50), outline=rgba(accent), width=3)
            elif weapon_id == "soul_split_katana":
                d.line((36, 20, 48, 8), fill=rgba(accent), width=2)
                d.point((47, 9), fill=rgba((255, 255, 255)))
    d.line((7, 55, 18, 55), fill=rgba(accent, 180), width=1)
    return image


def make_panel(index):
    accent = ACCENTS[index % len(ACCENTS)]
    dark = blend((5, 10, 20), accent, 0.16)
    lower = blend((4, 8, 17), accent, 0.08)
    image = gradient((192, 108), dark, lower, 400 + index * 31)
    d = ImageDraw.Draw(image)
    rng = random.Random(1200 + index * 29)

    # Quiet technical texture; keep the central field usable for game text.
    for _ in range(34):
        x, y = rng.randrange(8, 184), rng.randrange(8, 100)
        if rng.random() < 0.72:
            d.point((x, y), fill=rgba(blend(accent, (30, 43, 62), 0.6), 85))
    d.rounded_rectangle((5, 5, 186, 102), radius=5, fill=(8, 14, 27, 100),
                        outline=(51, 69, 91, 255), width=1)
    draw_border(d, (192, 108), accent, 2)
    d.rectangle((12, 13, 179, 27), fill=(8, 15, 29, 190))
    d.line((13, 28, 178, 28), fill=rgba(accent, 210), width=1)
    d.rectangle((14, 17, 17, 23), fill=rgba(accent))
    d.line((22, 19, 62 + (index % 5) * 4, 19), fill=rgba((174, 194, 218), 175), width=1)
    d.line((22, 23, 47 + (index % 7) * 3, 23), fill=rgba((91, 116, 145), 160), width=1)

    # Different frame geometry and faint sigil in each of the 20 screen tiles.
    motif = index % 5
    cx = 95 + (index % 3 - 1) * 13
    cy = 63 + (index % 2) * 3
    if motif == 0:
        d.ellipse((cx - 18, cy - 18, cx + 18, cy + 18), outline=rgba(accent, 100), width=2)
        d.ellipse((cx - 10, cy - 10, cx + 10, cy + 10), outline=rgba(accent, 75), width=1)
        d.line((cx - 27, cy, cx + 27, cy), fill=rgba(accent, 65), width=1)
    elif motif == 1:
        d.polygon([(cx, cy - 25), (cx + 22, cy), (cx, cy + 25), (cx - 22, cy)],
                  outline=rgba(accent, 100), fill=(0, 0, 0, 0))
        d.line((cx - 15, cy + 14, cx + 15, cy - 14), fill=rgba(accent, 70), width=1)
    elif motif == 2:
        for offset in (-16, 0, 16):
            d.arc((cx - 22 + offset // 2, cy - 18, cx + 22 + offset // 2, cy + 23),
                  205, 335, fill=rgba(accent, 80), width=1)
    elif motif == 3:
        for x in range(cx - 24, cx + 25, 8):
            d.line((x, cy - 17, x + 8, cy - 9), fill=rgba(accent, 65), width=1)
            d.line((x, cy + 17, x + 8, cy + 9), fill=rgba(accent, 65), width=1)
    else:
        d.line((cx - 27, cy - 18, cx - 8, cy, cx - 27, cy + 18),
               fill=rgba(accent, 90), width=2)
        d.line((cx + 27, cy - 18, cx + 8, cy, cx + 27, cy + 18),
               fill=rgba(accent, 90), width=2)

    # Lower information rails and corner readouts.
    d.line((13, 90, 179, 90), fill=(48, 66, 88, 255), width=1)
    d.rectangle((14, 94, 50 + (index % 6) * 5, 97), fill=rgba(accent, 185))
    d.rectangle((153, 94, 178, 97), fill=rgba(blend(accent, (255, 255, 255), 0.4), 135))
    d.rectangle((14, 34, 18, 68), fill=rgba(accent, 60))
    d.rectangle((174, 34, 178, 68), fill=rgba(accent, 60))
    return image


def tile_hashes(image, columns, rows, cell_w, cell_h, count):
    values = []
    for index in range(count):
        tile = image.crop(((index % columns) * cell_w, (index // columns) * cell_h,
                           (index % columns + 1) * cell_w, (index // columns + 1) * cell_h))
        values.append(hashlib.sha256(tile.tobytes()).hexdigest())
    return len(set(values))


def save_atlas(path, image):
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, format="PNG", optimize=True)
    with Image.open(path) as check:
        check.verify()
    with Image.open(path) as check:
        check.load()
        if check.size != image.size:
            raise RuntimeError(f"Dimension mismatch after encoding: {path}")
        if check.mode not in ("RGBA", "RGB"):
            raise RuntimeError(f"Unexpected PNG mode {check.mode}: {path}")
    return {
        "file": path.name,
        "width": image.width,
        "height": image.height,
        "mode": image.mode,
        "bytes": path.stat().st_size,
        "sha256": hashlib.sha256(path.read_bytes()).hexdigest(),
    }


def build():
    ATLAS_DIR.mkdir(parents=True, exist_ok=True)
    PREVIEW_DIR.mkdir(parents=True, exist_ok=True)

    icons = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    for index in range(59):
        icons.alpha_composite(make_icon(index), ((index % 8) * 32, (index // 8) * 32))

    weapons = Image.new("RGBA", (512, 128), (0, 0, 0, 0))
    for index, weapon_id in enumerate(WEAPON_IDS):
        weapons.alpha_composite(make_weapon(index, weapon_id),
                                ((index % 8) * 64, (index // 8) * 64))

    bosses = Image.new("RGBA", (256, 192), (0, 0, 0, 255))
    for index, spec in enumerate(BOSSES):
        bosses.alpha_composite(make_boss_portrait(index, spec),
                               ((index % 4) * 64, (index // 4) * 64))

    panels = Image.new("RGBA", (960, 432), (0, 0, 0, 255))
    for index in range(20):
        panels.alpha_composite(make_panel(index),
                               ((index % 5) * 192, (index // 5) * 108))

    atlases = {
        "reference_icons.png": icons,
        "weapon_icons.png": weapons,
        "boss_portraits.png": bosses,
        "ui_panels.png": panels,
    }
    report = {
        "generator": "Cursed Legacy Procedural Visual Forge",
        "generator_version": "1.0.0",
        "style": "original dark-fantasy pixel illustration with restrained luminous accents",
        "boss_order": [item[0] for item in BOSSES],
        "weapon_order": WEAPON_IDS,
        "icon_count": 59,
        "panel_count": 20,
        "atlases": [],
    }
    for filename, image in atlases.items():
        report["atlases"].append(save_atlas(ATLAS_DIR / filename, image))

    unique = {
        "icons": tile_hashes(icons, 8, 8, 32, 32, 59),
        "weapons": tile_hashes(weapons, 8, 2, 64, 64, 16),
        "bosses": tile_hashes(bosses, 4, 3, 64, 64, 12),
        "panels": tile_hashes(panels, 5, 4, 192, 108, 20),
    }
    expected = {"icons": 59, "weapons": 16, "bosses": 12, "panels": 20}
    if unique != expected:
        raise RuntimeError(f"Duplicate or empty generated tiles: {unique}; expected {expected}")
    report["unique_tiles"] = unique

    previews = [
        ("reference_icons_preview.png", icons, 3),
        ("weapon_icons_preview.png", weapons, 3),
        ("boss_portraits_preview.png", bosses, 4),
        ("ui_panels_preview.png", panels, 2),
    ]
    for filename, image, scale in previews:
        enlarged = image.resize((image.width * scale, image.height * scale), Image.Resampling.NEAREST)
        enlarged.save(PREVIEW_DIR / filename, format="PNG", optimize=True)

    (PREVIEW_DIR / "visual_generation_report.json").write_text(
        json.dumps(report, indent=2), encoding="utf-8"
    )
    print(json.dumps(report, indent=2))


if __name__ == "__main__":
    build()
