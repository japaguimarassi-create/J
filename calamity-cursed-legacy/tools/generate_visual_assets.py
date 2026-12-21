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
    channels = tuple(color)
    if len(channels) == 4:
        return (*channels[:3], round(channels[3] * alpha / 255))
    if len(channels) == 3:
        return (*channels, alpha)
    raise ValueError("Expected an RGB or RGBA color tuple")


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
    pale = (235, 244, 255)
    dark = blend(accent, (8, 13, 25), 0.72)
    d.ellipse((1, 1, 30, 30), fill=(9, 16, 28, 245),
              outline=rgba(blend(accent, (48, 66, 91), 0.35)), width=1)
    d.ellipse((4, 4, 27, 27), outline=rgba(accent, 135), width=1)

    # 0-9: Clan emblems, each with a distinct silhouette.
    if index == 0:  # No Lineage — unbroken empty ring.
        d.ellipse((8, 8, 24, 24), outline=rgba(pale), width=3)
        d.ellipse((14, 14, 18, 18), fill=rgba(accent))
    elif index == 1:  # Fujiwara — three ancestral figures.
        for x, y in ((7, 8), (13, 5), (19, 8)):
            d.ellipse((x, y, x + 6, y + 6), fill=rgba(accent))
            d.rounded_rectangle((x - 1, y + 7, x + 7, y + 21), radius=2, fill=rgba(pale))
    elif index == 2:  # Sugawara — four-leaf crest.
        for x, y in ((13, 5), (5, 13), (19, 13), (13, 20)):
            d.ellipse((x, y, x + 8, y + 8), fill=rgba(accent))
        d.line((16, 17, 16, 27), fill=rgba(pale), width=2)
    elif index == 3:  # Okkotsu — crowned ring.
        d.ellipse((8, 13, 24, 28), outline=rgba(pale), width=2)
        d.polygon([(6, 14), (8, 6), (13, 12), (16, 5), (20, 12), (25, 6), (27, 15)],
                  fill=rgba(accent), outline=rgba(pale))
    elif index == 4:  # Itadori — clenched fist.
        d.rounded_rectangle((7, 14, 25, 25), radius=4, fill=rgba(accent))
        for x in (7, 12, 17, 22):
            d.rounded_rectangle((x, 7, x + 5, 17), radius=2, fill=rgba(pale))
        d.polygon([(7, 18), (3, 16), (3, 22), (10, 25)], fill=rgba(accent))
    elif index == 5:  # Kugisaki — hammer and nail.
        d.line((9, 25, 21, 10), fill=rgba(pale), width=3)
        d.polygon([(17, 5), (26, 8), (23, 15), (15, 12)], fill=rgba(accent))
        d.line((6, 8, 12, 14), fill=rgba(pale), width=2)
    elif index == 6:  # Fushiguro — wolf mask.
        d.polygon([(16, 4), (8, 10), (5, 21), (13, 28), (19, 28), (27, 20), (24, 10)],
                  fill=rgba(accent), outline=rgba(pale))
        d.polygon([(8, 10), (5, 3), (15, 9)], fill=rgba(pale))
        d.polygon([(24, 10), (27, 3), (17, 9)], fill=rgba(pale))
        d.ellipse((10, 16, 14, 20), fill=rgba(dark))
        d.ellipse((18, 16, 22, 20), fill=rgba(dark))
        d.polygon([(13, 22), (19, 22), (16, 26)], fill=rgba(pale))
    elif index == 7:  # Gojo — infinity.
        d.ellipse((3, 10, 19, 23), outline=rgba(pale), width=3)
        d.ellipse((13, 10, 29, 23), outline=rgba(accent), width=3)
        d.line((13, 15, 19, 18), fill=rgba(pale), width=1)
    elif index == 8:  # Zenin — fox mask.
        d.polygon([(16, 4), (8, 10), (6, 21), (16, 28), (26, 21), (24, 10)],
                  fill=rgba(pale), outline=rgba(accent))
        d.polygon([(8, 10), (5, 3), (14, 9)], fill=rgba(accent))
        d.polygon([(24, 10), (27, 3), (18, 9)], fill=rgba(accent))
        d.ellipse((10, 16, 14, 20), fill=rgba(dark))
        d.ellipse((18, 16, 22, 20), fill=rgba(dark))
        d.line((16, 19, 16, 25), fill=rgba(accent), width=2)
    elif index == 9:  # Kamo — blood drop.
        d.polygon([(16, 4), (8, 16), (9, 23), (16, 28), (23, 23), (24, 16)],
                  fill=rgba(accent), outline=rgba(pale))
        d.ellipse((12, 17, 16, 22), fill=rgba(pale, 160))

    # 10-13: Starting paths.
    elif index == 10:  # Sorcerer — raised hand.
        d.rounded_rectangle((12, 17, 21, 28), radius=2, fill=rgba(accent))
        for x, top in ((7, 8), (12, 4), (17, 6), (22, 10)):
            d.rounded_rectangle((x, top, x + 4, 20), radius=2, fill=rgba(pale))
        d.arc((5, 15, 27, 30), 180, 350, fill=rgba(accent), width=2)
    elif index == 11:  # Barely any CE — dagger and two sparks.
        d.polygon([(17, 4), (22, 16), (15, 24), (12, 16)], fill=rgba(pale))
        d.line((13, 18, 8, 27), fill=rgba(accent), width=2)
        d.ellipse((4, 7, 8, 11), fill=rgba(accent))
        d.ellipse((24, 21, 28, 25), fill=rgba(pale))
    elif index == 12:  # Overwhelming CE — radiant core.
        d.ellipse((10, 10, 22, 22), fill=rgba(accent), outline=rgba(pale), width=2)
        for x1, y1, x2, y2 in ((16, 3, 16, 8), (16, 24, 16, 29), (3, 16, 8, 16),
                              (24, 16, 29, 16), (6, 6, 10, 10), (22, 22, 26, 26)):
            d.line((x1, y1, x2, y2), fill=rgba(pale), width=2)
    elif index == 13:  # No CE — fractured blade.
        d.line((8, 25, 23, 8), fill=rgba(pale), width=3)
        d.line((13, 19, 18, 24), fill=rgba(accent), width=3)
        d.line((20, 10, 25, 5), fill=rgba(pale), width=2)

    # 14-21: Individually named flaws.
    elif index == 14:  # Ravenous — teeth and jaws.
        d.arc((5, 5, 27, 27), 10, 170, fill=rgba(pale), width=3)
        d.arc((5, 5, 27, 27), 190, 350, fill=rgba(accent), width=3)
        for x in (9, 15, 21):
            d.polygon([(x, 12), (x + 3, 12), (x + 2, 18)], fill=rgba(pale))
    elif index == 15:  # Slow Learner — open book.
        d.polygon([(5, 8), (15, 10), (15, 26), (5, 23)], fill=rgba(accent), outline=rgba(pale))
        d.polygon([(17, 10), (27, 8), (27, 23), (17, 26)], fill=rgba(accent), outline=rgba(pale))
        d.line((16, 10, 16, 27), fill=rgba(pale), width=2)
        d.line((7, 14, 13, 15), fill=rgba(pale), width=1)
        d.line((19, 15, 25, 14), fill=rgba(pale), width=1)
    elif index == 16:  # Short Winded — hourglass.
        d.polygon([(7, 5), (25, 5), (17, 15), (25, 27), (7, 27), (15, 15)],
                  fill=rgba(accent), outline=rgba(pale))
        d.line((8, 7, 24, 7), fill=rgba(pale), width=2)
        d.line((8, 25, 24, 25), fill=rgba(pale), width=2)
    elif index == 17:  # Frail — cracked heart.
        d.polygon([(16, 27), (5, 16), (7, 9), (13, 8), (16, 12),
                   (20, 8), (26, 10), (27, 17)], fill=rgba(accent))
        d.line((18, 10, 14, 17, 19, 20, 14, 26), fill=rgba(pale), width=2)
    elif index == 18:  # Sluggish — snail.
        d.ellipse((8, 12, 24, 27), outline=rgba(pale), width=2)
        d.ellipse((12, 16, 21, 25), outline=rgba(accent), width=2)
        d.line((5, 26, 26, 26), fill=rgba(pale), width=2)
        d.line((21, 17, 24, 9), fill=rgba(accent), width=2)
        d.ellipse((22, 7, 26, 11), fill=rgba(pale))
    elif index == 19:  # Shallow Well — dry well.
        d.ellipse((7, 8, 25, 16), outline=rgba(pale), width=2)
        d.line((7, 12, 7, 26), fill=rgba(pale), width=2)
        d.line((25, 12, 25, 26), fill=rgba(pale), width=2)
        d.line((7, 26, 25, 26), fill=rgba(accent), width=3)
        d.line((12, 21, 21, 21), fill=rgba(accent), width=2)
    elif index == 20:  # Glass Jaw — fractured jaw.
        d.polygon([(6, 8), (26, 8), (24, 19), (19, 27), (10, 23)],
                  fill=rgba(accent), outline=rgba(pale))
        d.line((16, 15, 20, 19, 15, 24), fill=rgba(pale), width=2)
        d.line((10, 21, 24, 21), fill=rgba(pale), width=1)
    elif index == 21:  # Sparkless — extinguished spark.
        d.polygon([(16, 4), (19, 13), (26, 8), (22, 18), (28, 19),
                   (18, 26), (14, 19), (7, 23), (11, 14)],
                  fill=rgba(accent), outline=rgba(pale))
        d.line((7, 7, 25, 26), fill=rgba(dark), width=3)

    # 22-29: Traits and perks.
    elif index == 22:  # Six Eyes.
        d.ellipse((4, 10, 28, 23), outline=rgba(pale), width=2)
        for x in (8, 15, 22):
            d.ellipse((x, 13, x + 5, 20), fill=rgba(accent))
            d.point((x + 2, 16), fill=rgba(pale))
        d.arc((8, 4, 24, 28), 200, 340, fill=rgba(accent), width=1)
    elif index == 23:  # Sukuna's Vessel — marked face.
        d.polygon([(8, 7), (24, 7), (27, 16), (23, 26), (16, 29), (9, 24), (5, 15)],
                  fill=rgba(accent), outline=rgba(pale))
        d.line((9, 14, 14, 16), fill=rgba(dark), width=2)
        d.line((18, 16, 24, 14), fill=rgba(dark), width=2)
        d.line((12, 22, 20, 22), fill=rgba(pale), width=2)
        d.line((16, 18, 16, 25), fill=rgba(dark), width=1)
    elif index == 24:  # Chosen by the Sparks.
        d.polygon([(16, 4), (19, 12), (27, 8), (23, 16), (28, 23),
                   (18, 22), (15, 29), (12, 21), (4, 19), (12, 14), (9, 7)],
                  fill=rgba(accent), outline=rgba(pale))
        d.ellipse((14, 13, 19, 18), fill=rgba(pale))
    elif index == 25:  # Unmatched Prodigy — crowned star.
        d.polygon([(16, 7), (19, 14), (27, 14), (21, 19), (23, 27),
                   (16, 22), (9, 27), (11, 19), (5, 14), (13, 14)],
                  fill=rgba(accent), outline=rgba(pale))
        d.line((8, 8, 12, 13, 16, 6, 21, 13, 25, 8), fill=rgba(pale), width=2)
    elif index == 26:  # Soul Perception — eye within an orbit.
        d.polygon([(4, 16), (10, 9), (22, 9), (28, 16), (22, 23), (10, 23)],
                  outline=rgba(pale), fill=rgba(accent))
        d.ellipse((12, 11, 21, 21), fill=rgba(dark), outline=rgba(pale))
        d.ellipse((15, 14, 18, 18), fill=rgba(pale))
    elif index == 27:  # Iron Body — torso armor.
        d.polygon([(8, 7), (14, 10), (18, 8), (24, 11), (27, 17),
                   (22, 25), (16, 29), (10, 25), (5, 17)],
                  fill=rgba(accent), outline=rgba(pale))
        d.line((16, 11, 16, 25), fill=rgba(pale), width=2)
        d.line((9, 17, 23, 17), fill=rgba(dark), width=2)
    elif index == 28:  # Tireless — endless loop with motion marks.
        d.ellipse((4, 10, 18, 23), outline=rgba(pale), width=3)
        d.ellipse((14, 10, 28, 23), outline=rgba(accent), width=3)
        d.line((16, 3, 24, 3), fill=rgba(pale), width=2)
        d.polygon([(24, 1), (28, 3), (24, 5)], fill=rgba(accent))
    elif index == 29:  # Last Stand — damaged shield.
        d.polygon([(16, 5), (26, 9), (25, 20), (16, 28), (7, 20), (6, 9)],
                  fill=rgba(accent), outline=rgba(pale))
        d.line((16, 8, 12, 15, 19, 18, 14, 24), fill=rgba(pale), width=2)

    # 30-37: Keystones.
    elif index == 30:  # Black Flash Adept.
        d.polygon([(20, 3), (7, 17), (14, 17), (10, 28), (26, 12), (19, 12)],
                  fill=rgba((235, 222, 255)), outline=rgba(accent))
        d.ellipse((4, 4, 28, 28), outline=rgba(accent), width=1)
    elif index == 31:  # Haemorrhage.
        d.polygon([(16, 4), (8, 17), (9, 23), (16, 29), (23, 23), (24, 17)],
                  fill=rgba(accent), outline=rgba(pale))
        d.line((16, 13, 16, 25), fill=rgba(pale), width=2)
    elif index == 32:  # Sky Juggler — wings.
        d.polygon([(16, 15), (4, 7), (7, 18), (3, 26), (16, 21),
                   (29, 26), (25, 18), (28, 7)], fill=rgba(accent), outline=rgba(pale))
        d.line((16, 12, 16, 28), fill=rgba(pale), width=2)
    elif index == 33:  # Glass Cannon — crystal over a fracture.
        d.polygon([(16, 4), (24, 13), (21, 25), (11, 25), (8, 13)],
                  fill=rgba(accent), outline=rgba(pale))
        d.line((16, 7, 14, 16, 19, 20, 14, 25), fill=rgba(pale), width=2)
    elif index == 34:  # Riposte — crossed blades.
        d.line((6, 25, 25, 6), fill=rgba(pale), width=3)
        d.line((7, 7, 25, 25), fill=rgba(accent), width=3)
        d.line((3, 21, 10, 28), fill=rgba(pale), width=2)
        d.line((21, 3, 28, 10), fill=rgba(accent), width=2)
    elif index == 35:  # Afterimage — overlapping silhouettes.
        d.ellipse((5, 6, 18, 19), outline=rgba(pale), width=2)
        d.ellipse((15, 13, 28, 26), outline=rgba(accent), width=2)
        d.arc((2, 15, 22, 30), 185, 345, fill=rgba(pale), width=2)
        d.arc((12, 22, 30, 31), 185, 345, fill=rgba(accent), width=2)
    elif index == 36:  # Pack Leader — wolf paw and pack.
        d.ellipse((10, 15, 23, 27), fill=rgba(accent), outline=rgba(pale))
        for x, y in ((6, 8), (12, 4), (19, 6), (24, 11)):
            d.ellipse((x, y, x + 6, y + 7), fill=rgba(pale))
        d.line((6, 27, 26, 27), fill=rgba(accent), width=2)
    elif index == 37:  # Gravity Well — orbital rings.
        d.ellipse((4, 8, 28, 23), outline=rgba(accent), width=2)
        d.ellipse((8, 4, 24, 28), outline=rgba(pale), width=1)
        d.ellipse((13, 13, 19, 19), fill=rgba(accent))
        d.point((16, 16), fill=rgba(pale))

    # 38-58: Skill-tree nodes.
    elif index == 38:  # Start node.
        d.ellipse((7, 7, 25, 25), outline=rgba(pale), width=2)
        d.ellipse((12, 12, 20, 20), fill=rgba(accent))
        d.line((16, 2, 16, 6), fill=rgba(pale), width=2)
    elif index == 39:  # Predator's Stride.
        d.ellipse((8, 5, 15, 16), fill=rgba(accent))
        d.ellipse((18, 16, 25, 27), fill=rgba(pale))
        d.line((8, 21, 13, 26), fill=rgba(accent), width=2)
    elif index == 40:  # Tool Master.
        d.line((6, 25, 21, 8), fill=rgba(pale), width=3)
        d.polygon([(18, 5), (26, 7), (24, 15), (16, 13)], fill=rgba(accent))
        d.line((6, 9, 13, 16), fill=rgba(accent), width=3)
    elif index == 41:  # Nothing to Read — eye crossed out.
        d.ellipse((5, 10, 27, 23), outline=rgba(pale), width=2)
        d.ellipse((13, 13, 20, 20), fill=rgba(accent))
        d.line((6, 26, 26, 5), fill=rgba(accent), width=3)
    elif index == 42:  # Thick Hide.
        d.polygon([(16, 4), (25, 8), (24, 20), (16, 28), (8, 20), (7, 8)],
                  fill=rgba(accent), outline=rgba(pale))
        d.line((9, 14, 23, 14), fill=rgba(pale), width=2)
        d.line((16, 8, 16, 24), fill=rgba(dark), width=2)
    elif index == 43:  # Flesh Mends.
        d.polygon([(16, 26), (5, 16), (7, 9), (12, 8), (16, 12),
                   (20, 8), (25, 10), (27, 17)], fill=rgba(accent))
        d.rectangle((14, 12, 18, 23), fill=rgba(pale))
        d.rectangle((10, 16, 22, 20), fill=rgba(pale))
    elif index == 44:  # Barrier Breaker.
        d.arc((5, 5, 27, 27), 30, 300, fill=rgba(pale), width=3)
        d.line((17, 4, 13, 14, 19, 17, 12, 28), fill=rgba(accent), width=3)
    elif index == 45:  # Sorcerer Killer.
        d.line((5, 25, 24, 6), fill=rgba(pale), width=3)
        d.line((7, 7, 25, 25), fill=rgba(accent), width=3)
        d.ellipse((12, 12, 19, 19), outline=rgba(pale), width=1)
    elif index == 46:  # Walk Out — open doorway.
        d.rectangle((7, 5, 23, 28), outline=rgba(pale), width=2)
        d.line((18, 5, 26, 10, 26, 26), fill=rgba(accent), width=2)
        d.ellipse((17, 16, 19, 18), fill=rgba(pale))
    elif index == 47:  # Barrier Crash.
        d.ellipse((5, 5, 27, 27), outline=rgba(pale), width=2)
        d.line((16, 3, 12, 13, 18, 17, 10, 28), fill=rgba(accent), width=3)
    elif index == 48:  # Null Body.
        d.ellipse((10, 5, 22, 17), outline=rgba(pale), width=2)
        d.arc((6, 14, 26, 30), 180, 360, fill=rgba(accent), width=2)
        d.line((6, 22, 26, 22), fill=rgba(pale), width=1)
    elif index == 49:  # Rush.
        for y in (8, 15, 22):
            d.line((4, y, 19, y), fill=rgba(pale), width=2)
            d.polygon([(27, y), (18, y - 4), (18, y + 4)], fill=rgba(accent))
    elif index == 50:  # Hook Shot.
        d.line((9, 5, 9, 20), fill=rgba(pale), width=3)
        d.arc((9, 12, 28, 30), 5, 190, fill=rgba(accent), width=3)
        d.polygon([(23, 21), (29, 22), (26, 28)], fill=rgba(pale))
    elif index == 51:  # Upkick.
        d.polygon([(16, 4), (26, 16), (20, 16), (20, 27), (12, 27), (12, 16), (6, 16)],
                  fill=rgba(accent), outline=rgba(pale))
        d.line((16, 20, 16, 29), fill=rgba(pale), width=2)
    elif index == 52:  # Triple Kick.
        for x in (8, 15, 22):
            d.line((x, 26, x, 9), fill=rgba(accent), width=2)
            d.polygon([(x, 4), (x - 4, 11), (x + 4, 11)], fill=rgba(pale))
    elif index == 53:  # Axe Kick.
        d.line((12, 27, 19, 10), fill=rgba(pale), width=3)
        d.polygon([(15, 8), (20, 3), (28, 8), (23, 16)], fill=rgba(accent), outline=rgba(pale))
    elif index == 54:  # Bullet Barrage.
        for y in (8, 15, 22):
            d.line((4, y, 22, y), fill=rgba(pale), width=2)
            d.polygon([(28, y), (21, y - 4), (21, y + 4)], fill=rgba(accent))
    elif index == 55:  # Divergent Fist.
        d.rounded_rectangle((9, 14, 24, 27), radius=4, fill=rgba(accent), outline=rgba(pale))
        for x in (8, 13, 18):
            d.rounded_rectangle((x, 6, x + 5, 17), radius=2, fill=rgba(pale))
        d.line((4, 20, 7, 16), fill=rgba(accent), width=2)
    elif index == 56:  # Flurry.
        for offset in (0, 6, 12):
            d.arc((3 + offset, 4, 24 + offset, 25), 200, 345, fill=rgba(pale if offset == 6 else accent), width=2)
        d.line((4, 26, 27, 26), fill=rgba(accent), width=1)
    elif index == 57:  # Drop Kick.
        d.ellipse((7, 5, 13, 11), fill=rgba(pale))
        d.line((12, 11, 19, 19, 27, 22), fill=rgba(accent), width=3)
        d.line((18, 18, 10, 26), fill=rgba(pale), width=3)
        d.line((23, 22, 28, 17), fill=rgba(accent), width=2)
    else:  # Clean Read — precise crosshair.
        d.ellipse((7, 7, 25, 25), outline=rgba(pale), width=2)
        d.ellipse((13, 13, 19, 19), outline=rgba(accent), width=2)
        d.line((16, 2, 16, 9), fill=rgba(accent), width=2)
        d.line((16, 23, 16, 30), fill=rgba(accent), width=2)
        d.line((2, 16, 9, 16), fill=rgba(accent), width=2)
        d.line((23, 16, 30, 16), fill=rgba(accent), width=2)

    d.point((6, 6), fill=rgba((255, 255, 255), 170))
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
        ((220, 230, 242), (235, 78, 105)), ((148, 118, 205), (223, 83, 185))
    ]
    metal, accent = palettes[index]
    dark = (15, 20, 31, 255)
    shadow = (5, 9, 16, 255)
    highlight = (245, 249, 255, 255)
    wood = (129, 83, 53, 255)

    def edge(points, width=6, color=dark):
        d.line(points, fill=color, width=width, joint="curve")

    def blade(points, fill=None):
        d.polygon(points, fill=rgba(fill or metal), outline=rgba(highlight))

    def grip(points, width=5):
        edge(points, width, shadow)
        edge(points, max(2, width - 2), wood)
        edge(points, 2, rgba(accent))

    if weapon_id == "katana":
        blade([(14, 52), (8, 45), (45, 5), (57, 7), (25, 54)], metal)
        d.line((18, 47, 47, 12), fill=rgba(highlight), width=2)
        grip([(8, 45), (19, 56)], 8)
        edge([(4, 41), (18, 54)], 5, rgba(accent))
        d.ellipse((14, 49, 22, 57), fill=rgba(metal), outline=rgba(highlight))
    elif weapon_id == "tanto":
        blade([(17, 45), (12, 39), (40, 13), (55, 10), (49, 24), (24, 48)], metal)
        d.line((24, 40, 45, 19), fill=rgba(highlight), width=2)
        grip([(11, 40), (23, 52)], 8)
        edge([(8, 37), (20, 49)], 4, rgba(accent))
        d.ellipse((18, 45, 26, 53), fill=rgba(metal), outline=rgba(highlight))
    elif weapon_id == "scepter":
        grip([(32, 57), (32, 13)], 8)
        d.ellipse((17, 3, 47, 31), fill=rgba(accent), outline=rgba(highlight), width=3)
        d.polygon([(32, 7), (41, 16), (32, 27), (23, 16)], fill=rgba(metal), outline=rgba(highlight))
        d.line((32, 28, 32, 51), fill=rgba(highlight), width=2)
        d.ellipse((27, 49, 37, 59), fill=rgba(wood), outline=rgba(metal))
    elif weapon_id == "glaive_staff":
        # Long pole with a forward-curving blade at its head.
        edge([(28, 61), (34, 13)], 8, shadow)
        edge([(29, 59), (35, 14)], 4, rgba(wood))
        d.line((30, 54, 34, 20), fill=rgba(accent), width=2)
        blade([(33, 21), (31, 11), (38, 5), (52, 3), (61, 10),
               (57, 20), (49, 16), (43, 10), (39, 25)], metal)
        d.arc((34, 5, 61, 28), 190, 340, fill=rgba(highlight), width=2)
        d.ellipse((25, 54, 34, 63), fill=rgba(accent), outline=rgba(highlight))
    elif weapon_id == "glock":
        d.polygon([(4, 16), (56, 16), (61, 22), (54, 29), (39, 29),
                   (37, 55), (22, 55), (22, 31), (6, 28)],
                  fill=rgba(metal), outline=rgba(highlight))
        d.rectangle((25, 29, 34, 51), fill=rgba(shadow), outline=rgba(accent))
        d.rectangle((10, 19, 51, 23), fill=rgba(highlight))
        d.rectangle((48, 17, 59, 20), fill=rgba(accent))
        d.line((8, 29, 19, 29), fill=rgba(dark), width=3)
    elif weapon_id == "bow":
        d.arc((4, 3, 58, 61), 270, 90, fill=rgba(dark), width=9)
        d.arc((7, 5, 55, 59), 270, 90, fill=rgba(metal), width=5)
        d.line((11, 8, 11, 56), fill=rgba(highlight), width=2)
        d.line((11, 32, 57, 32), fill=rgba(accent), width=2)
        d.polygon([(55, 27), (63, 32), (55, 37)], fill=rgba(highlight))
        d.ellipse((7, 28, 15, 36), fill=rgba(metal), outline=rgba(highlight))
    elif weapon_id == "inverted_spear_of_heaven":
        grip([(27, 59), (37, 7)], 7)
        blade([(31, 5), (17, 18), (31, 26), (45, 17)], metal)
        blade([(34, 22), (24, 35), (39, 38), (47, 26)], accent)
        d.line((34, 12, 29, 28), fill=rgba(highlight), width=2)
        d.ellipse((22, 51, 32, 61), fill=rgba(wood), outline=rgba(metal))
    elif weapon_id == "dual_pistols":
        # Two separate, readable sidearms with distinct grips and barrels.
        d.polygon([(3, 10), (29, 10), (34, 15), (30, 22), (22, 22),
                   (20, 38), (11, 38), (12, 23), (4, 20)],
                  fill=rgba(metal), outline=rgba(highlight))
        d.rectangle((13, 23, 19, 34), fill=rgba(shadow))
        d.line((5, 13, 29, 13), fill=rgba(highlight), width=2)
        d.polygon([(35, 30), (59, 30), (63, 35), (59, 42), (52, 42),
                   (50, 57), (41, 57), (42, 43), (35, 40)],
                  fill=rgba(accent), outline=rgba(highlight))
        d.rectangle((43, 43, 49, 54), fill=rgba(shadow))
        d.line((37, 33, 59, 33), fill=rgba(highlight), width=2)
    elif weapon_id == "mei_meis_axe":
        grip([(10, 57), (47, 10)], 9)
        blade([(36, 7), (57, 5), (61, 18), (54, 34), (39, 31), (31, 20)], metal)
        d.line((43, 12, 56, 11), fill=rgba(highlight), width=2)
        d.ellipse((5, 51, 15, 61), fill=rgba(wood), outline=rgba(accent))
    elif weapon_id == "rapier":
        edge([(10, 56), (51, 5)], 7)
        edge([(12, 53), (50, 7)], 3, rgba(metal))
        d.line((5, 41, 24, 57), fill=rgba(accent), width=4)
        d.line((8, 38, 27, 54), fill=rgba(highlight), width=2)
        d.ellipse((6, 51, 15, 60), fill=rgba(wood), outline=rgba(metal))
        d.polygon([(47, 7), (59, 2), (55, 14)], fill=rgba(highlight))
    elif weapon_id == "kamutoke":
        grip([(31, 57), (31, 13)], 9)
        d.polygon([(25, 17), (14, 8), (19, 3), (32, 12), (42, 2), (48, 8),
                   (39, 19), (48, 31), (41, 36), (31, 26), (19, 38), (13, 31)],
                  fill=rgba(metal), outline=rgba(highlight))
        d.line((30, 11, 21, 23, 34, 23, 25, 34), fill=rgba(accent), width=3)
        d.ellipse((26, 49, 36, 59), fill=rgba(accent), outline=rgba(highlight))
    elif weapon_id == "cataclysmic_chain":
        points = [(6, 53), (13, 44), (20, 37), (27, 29), (34, 22), (42, 15), (51, 9)]
        edge(points, 7, shadow)
        for x, y in points:
            d.ellipse((x - 4, y - 3, x + 5, y + 3), outline=rgba(metal), width=3)
        d.polygon([(48, 8), (61, 3), (57, 17), (51, 14)], fill=rgba(accent), outline=rgba(highlight))
        d.line((52, 13, 62, 22), fill=rgba(highlight), width=2)
    elif weapon_id == "playful_cloud":
        # Three heavy linked baton segments, filling the full icon cell.
        edge([(5, 54), (22, 36)], 11, shadow)
        edge([(22, 36), (42, 53)], 11, shadow)
        edge([(42, 53), (59, 27)], 11, shadow)
        edge([(5, 54), (22, 36)], 7, rgba(wood))
        edge([(22, 36), (42, 53)], 7, rgba(wood))
        edge([(42, 53), (59, 27)], 7, rgba(wood))
        for x, y in ((22, 36), (42, 53)):
            d.ellipse((x - 7, y - 7, x + 7, y + 7), fill=rgba(metal), outline=rgba(highlight), width=2)
            d.ellipse((x - 3, y - 3, x + 3, y + 3), fill=rgba(accent))
    elif weapon_id == "chain_of_a_thousand_miles":
        points = [(4, 10), (12, 7), (19, 14), (25, 21), (32, 28), (39, 36), (47, 44), (59, 54)]
        edge(points, 7, shadow)
        for x, y in points:
            d.ellipse((x - 4, y - 3, x + 5, y + 4), outline=rgba(metal), width=3)
        d.polygon([(53, 45), (63, 55), (52, 60)], fill=rgba(accent), outline=rgba(highlight))
    elif weapon_id == "soul_split_katana":
        blade([(9, 54), (6, 47), (47, 4), (59, 6), (24, 59)], metal)
        d.line((17, 48, 50, 13), fill=rgba(highlight), width=2)
        d.line((18, 45, 38, 24), fill=rgba(accent), width=3)
        grip([(6, 45), (18, 57)], 8)
        d.ellipse((12, 50, 21, 59), fill=rgba(accent), outline=rgba(highlight))
    elif weapon_id == "inventory_curse":
        d.ellipse((7, 6, 57, 58), fill=rgba(dark), outline=rgba(accent), width=3)
        d.ellipse((14, 13, 50, 49), fill=rgba(metal), outline=rgba(highlight), width=2)
        d.ellipse((21, 19, 43, 42), fill=rgba(dark), outline=rgba(accent), width=3)
        d.ellipse((27, 24, 37, 37), fill=rgba(highlight))
        d.ellipse((30, 27, 34, 34), fill=rgba(accent))
        d.arc((9, 20, 25, 58), 105, 250, fill=rgba(accent), width=3)
        d.arc((39, 4, 57, 42), 40, 205, fill=rgba(accent), width=3)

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
