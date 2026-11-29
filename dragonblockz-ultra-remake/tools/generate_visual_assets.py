from pathlib import Path
from PIL import Image, ImageDraw
import random

ROOT = Path("src/main/resources/assets/dbzur/textures")
ACTORS = ROOT / "entity/actors"
RACES = ROOT / "entity/races"
FACES = ROOT / "entity/faces"
HAIR = ROOT / "entity/hair"
ICONS = ROOT / "gui/races"
for folder in (ACTORS, RACES, FACES, HAIR, ICONS):
    folder.mkdir(parents=True, exist_ok=True)
    for stale in folder.glob("*.png"):
        stale.unlink()

RACE_PALETTES = {
    "adaptive_alien": ((133,178,190),(34,52,72),(70,112,142),(215,163,81)),
    "ancient_oni": ((171,91,94),(47,19,30),(102,34,47),(237,176,83)),
    "angel": ((220,199,235),(42,47,104),(79,89,158),(215,190,111)),
    "arcosian": ((224,230,240),(35,39,70),(86,111,168),(179,83,184)),
    "bio_android": ((151,191,123),(24,54,43),(62,123,73),(221,185,62)),
    "cerealian": ((195,147,113),(48,36,38),(89,70,71),(207,91,70)),
    "demon": ((174,105,126),(47,19,43),(90,35,82),(219,83,75)),
    "dragonkin": ((131,170,112),(38,62,41),(75,105,57),(215,175,84)),
    "elite_saiyan": ((190,143,112),(24,24,32),(37,51,78),(222,181,85)),
    "frost_demon": ((229,234,244),(36,46,83),(91,124,185),(176,94,194)),
    "glind": ((155,185,220),(34,45,93),(74,100,158),(218,186,84)),
    "half_saiyan": ((205,158,126),(37,30,28),(57,67,89),(218,178,81)),
    "hera": ((171,153,194),(38,32,61),(74,76,113),(219,170,75)),
    "human": ((194,149,117),(45,34,29),(74,87,110),(202,84,68)),
    "kai": ((167,192,221),(35,42,96),(82,103,165),(220,184,89)),
    "low_class_saiyan": ((178,129,96),(31,27,29),(67,54,48),(194,67,53)),
    "majin": ((228,150,179),(64,28,60),(126,52,95),(230,191,91)),
    "martial_human": ((191,145,116),(50,32,28),(193,72,55),(233,204,129)),
    "namekian_clan": ((105,178,112),(30,67,56),(78,115,77),(205,185,104)),
    "namekian_warrior": ((87,159,103),(23,57,48),(51,94,69),(225,175,77)),
    "saiyan": ((188,139,106),(28,25,32),(43,53,77),(223,180,83)),
    "spiritual_human": ((213,174,145),(52,47,71),(81,91,129),(229,200,130)),
    "tuffle": ((180,174,159),(40,50,58),(85,106,115),(187,99,61)),
    "yardratian": ((136,181,158),(36,45,60),(77,90,108),(199,94,119))
}

ACTOR_PALETTES = {
    "android_sentinel": ((194,154,126),(35,39,51),(48,65,94),(191,57,74),(180,196,213)),
    "arcosian_guard": ((222,230,242),(29,35,67),(66,95,164),(151,73,190),(208,221,239)),
    "bio_android_stalker": ((151,190,120),(23,51,43),(53,121,72),(216,179,62),(44,91,70)),
    "cerealian_sniper": ((194,145,112),(37,36,52),(80,82,112),(215,91,67),(175,190,205)),
    "demon_raider": ((178,112,129),(48,19,43),(82,35,79),(223,79,76),(170,106,132)),
    "galactic_soldier": ((168,132,108),(26,35,62),(71,83,119),(198,51,65),(186,199,215)),
    "hera_bounty_hunter": ((172,151,196),(35,31,61),(69,68,111),(224,167,61),(177,188,212)),
    "kai_scholar": ((151,183,218),(29,44,93),(74,102,159),(219,183,77),(222,226,240)),
    "majin_outcast": ((224,147,177),(68,28,61),(127,54,94),(228,193,89),(213,180,183)),
    "namekian_elder": ((103,174,112),(30,67,56),(81,111,73),(205,181,91),(210,217,184)),
    "saiyan_raider": ((187,139,108),(30,28,34),(38,51,78),(218,177,85),(178,192,207)),
    "saiyan_vanguard_ally": ((190,145,114),(29,27,35),(39,58,86),(85,188,209),(196,208,220)),
    "yardratian_mentor": ((132,179,158),(38,45,60),(75,88,105),(201,95,119),(199,211,200)),
    "kai_guardian_ally": ((151,183,218),(29,44,93),(74,102,159),(219,183,77),(222,226,240)),
    "namekian_scout_ally": ((103,174,112),(30,67,56),(81,111,73),(205,181,91),(210,217,184)),
    "saiyan_vanguard_ally": ((187,139,108),(30,28,34),(38,51,78),(218,177,85),(178,192,207))
}

def shade(color, factor):
    return tuple(max(0, min(255, int(channel * factor))) for channel in color)

def blend(base, overlay, weight=0.58):
    return tuple(max(0, min(255, int(left * (1.0 - weight) + right * weight)))
                 for left, right in zip(base, overlay))

ERAS = {
    "classic": ((196, 82, 54), (224, 181, 77), (64, 97, 139)),
    "z": ((47, 67, 103), (193, 53, 63), (213, 196, 150)),
    "gt": ((75, 48, 91), (193, 124, 56), (123, 158, 91)),
    "super": ((63, 99, 157), (222, 187, 82), (86, 207, 222))
}

def draw_actor(actor_id, palette, era):
    skin, hair, base_cloth, base_accent, base_metal = palette
    era_cloth, era_accent, era_metal = ERAS[era]
    cloth = blend(base_cloth, era_cloth)
    accent = blend(base_accent, era_accent)
    metal = blend(base_metal, era_metal)
    image = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    rng = random.Random(actor_id)
    def box(coords, color, outline=None):
        draw.rectangle(coords, fill=(*color, 255), outline=(*outline, 255) if outline else None)
    def seam(x1, y1, x2, y2, color):
        draw.line((x1, y1, x2, y2), fill=(*color, 255), width=1)

    box((8,8,15,15), skin)
    box((8,8,15,9), shade(skin,1.16))
    box((8,14,15,15), shade(skin,.72))
    for x in (9,14):
        box((x,11,x+1,12), shade(accent,.9))
        draw.point((x,11), fill=(25,27,35,255))
        draw.point((x+1,11), fill=(246,246,236,255))
    seam(11,14,13,14,shade(accent,.7))
    draw.point((12,13), fill=shade(skin,.62)+(255,))
    box((0,0,7,7), shade(skin,.83))
    box((16,0,23,7), shade(skin,.74))
    box((32,0,47,7), hair)
    box((32,0,47,1), shade(hair,1.35))
    for i in range(10):
        x = 33 + i
        if rng.random() > .2:
            draw.polygon([(x,4),(x+1,-1),(x+3,4)], fill=(*shade(hair,1.2 if i % 2 else .72),255))

    box((20,20,27,31), cloth)
    box((20,20,27,22), shade(cloth,1.35))
    box((20,29,27,31), shade(cloth,.55))
    box((21,23,26,27), shade(cloth,1.2))
    box((22,24,25,26), accent)
    box((23,24,24,26), metal)
    seam(20,27,27,27,shade(cloth,.48))
    box((20,28,27,29), metal)
    box((23,28,24,29), accent)
    box((32,20,39,31), shade(cloth,.75))
    box((34,23,37,28), shade(cloth,.45))

    for coords in ((44,20,47,31),(36,52,39,63),(52,20,55,31),(44,52,47,63)):
        box(coords, skin)
        seam(coords[0],coords[1],coords[0],coords[3],shade(skin,.68))
        seam(coords[2],coords[1],coords[2],coords[3],shade(skin,1.2))
        seam(coords[0],coords[1]+4,coords[2],coords[1]+4,accent)
    for coords in ((4,20,7,31),(20,52,23,63),(12,20,15,31),(28,52,31,63)):
        box(coords, shade(cloth,.58))
        box((coords[0],coords[1],coords[2],coords[1]+3), cloth)
        box((coords[0],coords[3]-3,coords[2],coords[3]), metal)
        seam(coords[0],coords[1]+2,coords[2],coords[1]+2,accent)

    box((104,24,119,31), shade(skin,.82))
    seam(104,27,119,27,shade(skin,1.22))
    box((0,64,15,71), metal)
    box((1,65,14,70), cloth)
    box((32,64,47,69), accent)
    box((33,65,46,68), shade(cloth,.55))
    box((56,64,71,71), shade(cloth,.7))
    for x in range(57,71,4):
        draw.polygon([(x,70),(x+2,62),(x+4,70)], fill=(*accent,255))
    box((92,0,99,7), metal)
    box((94,2,98,5), accent)
    box((95,2,97,4), (91,222,234))
    box((104,0,119,7), shade(cloth,.85))
    box((104,16,119,23), accent)
    seam(105,19,118,19,metal)
    for _ in range(18):
        x, y = rng.randrange(20,48), rng.randrange(20,32)
        pigment = metal if rng.random() < .6 else accent
        draw.point((x,y), fill=(*pigment,255))
    image.save(ACTORS / f"{actor_id}_{era}.png", optimize=True)

for actor_id, palette in ACTOR_PALETTES.items():
    for era in ERAS:
        draw_actor(actor_id, palette, era)

def draw_race_overlay(race_id, palette, era):
    skin, dark, base_cloth, base_accent = palette
    era_cloth, era_accent, metal = ERAS[era]
    cloth = blend(base_cloth, era_cloth)
    accent = blend(base_accent, era_accent)
    image = Image.new("RGBA", (64,64), (0,0,0,0))
    draw = ImageDraw.Draw(image)
    def rect(coords, color):
        draw.rectangle(coords, fill=(*color,255))
    def seam(x1, y1, x2, y2, color):
        draw.line((x1,y1,x2,y2), fill=(*color,255), width=1)
    skin_light = shade(skin,1.22)
    skin_dark = shade(skin,.72)
    cloth_light = shade(cloth,1.3)
    cloth_dark = shade(cloth,.52)
    accent_light = shade(accent,1.25)

    rect((8,0,15,7),skin_light)
    rect((16,0,23,7),skin_dark)
    rect((0,8,7,15),skin_dark)
    rect((8,8,15,15),skin)
    rect((16,8,23,15),shade(skin,.92))
    rect((24,8,31,15),skin_dark)
    rect((8,8,15,9),skin_light)
    rect((8,14,15,15),skin_dark)

    rect((20,16,27,19),cloth_light)
    rect((28,16,35,19),cloth_dark)
    rect((16,20,19,31),cloth_dark)
    rect((20,20,27,31),cloth)
    rect((28,20,31,31),cloth_dark)
    rect((32,20,39,31),shade(cloth,.74))
    rect((20,21,27,23),accent)
    rect((21,21,26,21),accent_light)
    rect((20,28,27,29),metal)
    rect((23,24,24,27),accent_light)
    seam(20,30,27,30,shade(cloth,.36))

    for x,y in ((40,16),(32,48)):
        rect((x+4,y,x+7,y+3),skin_light)
        rect((x+8,y,x+11,y+3),skin_dark)
        rect((x,y+4,x+3,y+15),skin_dark)
        rect((x+4,y+4,x+7,y+15),skin)
        rect((x+8,y+4,x+11,y+15),skin)
        rect((x+12,y+4,x+15,y+15),skin_dark)
        rect((x+4,y+4,x+7,y+7),cloth)
        rect((x+4,y+8,x+7,y+9),accent)
        rect((x+4,y+10,x+7,y+15),skin)
        rect((x+4,y+14,x+7,y+15),accent)
        seam(x+4,y+4,x+4,y+15,shade(skin,.58))
        seam(x+7,y+4,x+7,y+15,skin_light)

    for x,y in ((0,16),(16,48)):
        rect((x+4,y,x+7,y+3),cloth_light)
        rect((x+8,y,x+11,y+3),cloth_dark)
        rect((x,y+4,x+3,y+15),cloth_dark)
        rect((x+4,y+4,x+7,y+15),cloth)
        rect((x+8,y+4,x+11,y+15),cloth)
        rect((x+12,y+4,x+15,y+15),cloth_dark)
        rect((x+4,y+9,x+11,y+10),accent)
        rect((x+4,y+12,x+11,y+15),dark)
        rect((x+4,y+14,x+11,y+15),metal)

    rect((21,25,26,27),accent)
    rect((21,26,26,27),accent_light)
    rect((4,24,7,25),metal)
    rect((20,58,23,59),accent)
    rect((36,56,39,58),accent)

    if "namekian" in race_id or race_id == "dragonkin":
        seam(45,22,45,28,accent_light)
        seam(54,22,54,28,accent_light)
        rect((10,8,13,8),skin_light)
        rect((29,10,30,13),accent)
    elif race_id in ("arcosian","frost_demon"):
        rect((9,8,14,8),skin_light)
        seam(10,12,13,12,accent)
        rect((1,10,2,12),accent)
        rect((29,10,30,12),accent)
    elif race_id in ("majin","ancient_oni","demon"):
        rect((9,9,14,9),skin_light)
        rect((12,13,13,14),accent)
    elif race_id in ("bio_android","tuffle"):
        seam(9,13,14,13,dark)
        for x in (45,47,53,55):
            draw.point((x,25),fill=(*accent,255))
    elif "saiyan" in race_id:
        rect((9,8,14,9),skin_light)
        rect((21,21,26,22),accent)

    image.save(RACES / f"{race_id}_{era}.png", optimize=True)

def draw_portrait(race_id, palette, era):
    skin, dark, base_cloth, base_accent = palette
    era_cloth, era_accent, _ = ERAS[era]
    cloth = blend(base_cloth, era_cloth)
    accent = blend(base_accent, era_accent)
    image = Image.new("RGBA",(64,64),(14,20,34,255))
    draw = ImageDraw.Draw(image)
    draw.rectangle((2,2,61,61),outline=(*shade(accent,1.05),255),width=2)
    draw.rectangle((7,43,56,59),fill=(*shade(cloth,.72),255))
    draw.polygon([(12,63),(17,43),(47,43),(53,63)],fill=(*cloth,255))
    draw.rectangle((19,14,45,43),fill=(*skin,255))
    draw.rectangle((21,10,43,17),fill=(*shade(skin,1.12),255))
    draw.rectangle((21,25,27,28),fill=(25,28,35,255))
    draw.rectangle((37,25,43,28),fill=(25,28,35,255))
    draw.point((24,25),fill=(240,243,236,255))
    draw.point((40,25),fill=(240,243,236,255))
    draw.line((30,33,34,33),fill=(*shade(skin,.63),255))
    draw.line((29,37,35,37),fill=(*accent,255))
    if "saiyan" in race_id:
        draw.polygon([(17,23),(17,10),(22,13),(26,3),(30,13),(35,1),(39,13),(47,7),(46,24)],fill=(*dark,255))
    elif "namekian" in race_id or race_id == "dragonkin":
        draw.rectangle((21,7,43,15),fill=(*shade(skin,.9),255))
        draw.line((30,8,31,1),fill=(*accent,255),width=2)
    elif race_id in ("arcosian","frost_demon"):
        draw.polygon([(18,19),(19,8),(26,12),(32,5),(39,12),(46,8),(47,21)],fill=(*shade(skin,.78),255))
    elif race_id in ("majin","ancient_oni","demon"):
        draw.rectangle((20,9,44,18),fill=(*dark,255))
        draw.polygon([(19,15),(14,6),(23,12)],fill=(*accent,255))
        draw.polygon([(41,12),(49,5),(46,17)],fill=(*accent,255))
    elif race_id in ("angel","kai","glind"):
        draw.polygon([(18,20),(22,7),(31,12),(42,7),(47,20)],fill=(*dark,255))
        draw.ellipse((27,2,37,7),fill=(*accent,255))
    else:
        draw.polygon([(18,19),(21,8),(26,12),(31,6),(38,12),(43,8),(47,20)],fill=(*dark,255))
    draw.rectangle((7,56,57,60),fill=(*accent,255))
    image.save(ICONS / f"{race_id}_{era}.png", optimize=True)

for race_id, palette in RACE_PALETTES.items():
    for era in ERAS:
        draw_race_overlay(race_id, palette, era)
        draw_portrait(race_id, palette, era)

for nose in range(1,3):
    for mouth in range(1,4):
        for eyes in range(1,7):
            image = Image.new("RGBA",(64,64),(0,0,0,0))
            draw = ImageDraw.Draw(image)
            if eyes == 1: eye_boxes = ((9,11,10,11),(13,11,14,11))
            elif eyes == 2: eye_boxes = ((9,10,11,12),(13,10,15,12))
            elif eyes == 3: eye_boxes = ((9,11,11,12),(13,11,15,12))
            elif eyes == 4: eye_boxes = ((9,10,10,12),(14,10,15,12))
            elif eyes == 5: eye_boxes = ((9,11,11,11),(13,11,15,11))
            else: eye_boxes = ((9,10,11,11),(13,10,15,11))
            for coords in eye_boxes:
                draw.rectangle(coords,fill=(30,31,39,255))
                if eyes <= 4:
                    draw.point((coords[0]+1,coords[1]),fill=(238,240,234,255))
            draw.line((9,9,11,9),fill=(45,33,31,255))
            draw.line((13,9,15,9),fill=(45,33,31,255))
            if nose == 1:
                draw.point((12,13),fill=(116,79,66,255))
            else:
                draw.line((11,12,12,13),fill=(116,79,66,255))
                draw.point((13,13),fill=(116,79,66,255))
            if mouth == 1:
                draw.line((11,14,13,14),fill=(108,45,56,255))
            elif mouth == 2:
                draw.line((10,14,14,14),fill=(108,45,56,255))
                draw.point((12,15),fill=(194,94,100,255))
            else:
                draw.point((11,14),fill=(108,45,56,255))
                draw.point((13,14),fill=(108,45,56,255))
                draw.point((12,15),fill=(108,45,56,255))
            image.save(FACES / f"nose_{nose}_mouth_{mouth}_eyes_{eyes}.png",optimize=True)

hair = Image.new("RGBA",(64,64),(255,255,255,255))
draw = ImageDraw.Draw(hair)
for x in range(64):
    tone = 226 if x % 4 == 0 else 255
    draw.line((x,0,x,63),fill=(tone,tone,tone,255))
for y in range(0,64,8):
    draw.line((0,y,63,y),fill=(244,244,244,255))
hair.save(HAIR / "hair_base.png", optimize=True)

expected = {
    "actors": (ACTORS,60,(128,128)),
    "races": (RACES,96,(64,64)),
    "faces": (FACES,36,(64,64)),
    "hair": (HAIR,1,(64,64)),
    "race_icons": (ICONS,96,(64,64))
}
for name,(folder,count,size) in expected.items():
    files = sorted(folder.glob("*.png"))
    if len(files) != count:
        raise SystemExit(f"{name}: expected {count}, found {len(files)}")
    for path in files:
        with Image.open(path) as image:
            if image.size != size or image.mode != "RGBA":
                raise SystemExit(f"{path}: expected RGBA {size}, found {image.mode} {image.size}")
print("Generated 289 original visual assets: 60 actor-era textures, 96 race-era skins, 96 race-era portraits, 36 face variants, 1 hair atlas.")
