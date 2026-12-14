import argparse, json, random, shutil, zipfile
from pathlib import Path
from PIL import Image, ImageDraw
from asset_catalog import BLOCK_TEXTURES, ITEM_TEXTURES, PLAYER_ORIGINS, PLAYER_HYBRIDS, NPC_ARCHETYPES
from gecko_asset_generator import generate_gecko_assets
from worldgen_generator import generate_worldgen_assets

P = {
"human":((204,158,126),(85,57,43),(150,103,65),(76,95,74),(211,174,104)),
"emberkin":((190,126,91),(39,25,27),(168,65,39),(70,37,38),(255,132,55)),
"cinerian":((177,172,163),(24,24,30),(74,65,61),(43,42,45),(255,112,55)),
"glassborn":((205,221,226),(35,58,76),(97,165,189),(36,73,91),(137,242,255)),
"mycelian":((195,170,137),(48,65,44),(111,139,78),(50,79,57),(205,211,111)),
"abyssari":((137,177,185),(20,50,63),(37,112,129),(29,68,82),(91,223,220)),
"ferrosanguine":((178,143,119),(31,37,42),(92,101,108),(48,54,61),(223,147,71)),
"resonant":((208,186,156),(53,48,82),(94,88,151),(42,49,77),(174,160,255)),
"riftbound":((166,154,185),(28,22,51),(88,60,129),(38,29,69),(187,115,255)),
"verdant":((188,165,126),(35,65,41),(81,132,65),(36,82,48),(172,224,111)),
"draconic":((196,143,111),(44,29,29),(125,57,44),(60,35,35),(255,170,65)),
"astral":((218,198,178),(37,42,78),(83,113,165),(35,45,78),(155,207,255)),
"umbral":((151,143,159),(17,16,27),(61,52,87),(31,28,49),(180,117,231)),
"tideborn":((174,194,191),(20,54,67),(46,117,129),(28,71,82),(104,226,214)),
"skyrend":((211,197,178),(50,64,83),(117,150,177),(43,66,87),(174,221,255)),
"hollowborn":((178,176,164),(36,35,39),(93,91,97),(48,47,51),(209,200,178)),
"wyrmblood":((197,144,109),(49,31,24),(130,75,44),(57,40,31),(255,188,74)),
"lumenborn":((231,214,186),(77,69,49),(192,164,98),(86,77,54),(255,238,166))
}
def sh(c,n): return tuple(max(0,min(255,x+n)) for x in c)
def mix(a,b,t): return tuple(int(a[i]*(1-t)+b[i]*t) for i in range(3))
def save(im,p):
    p.parent.mkdir(parents=True,exist_ok=True); im.save(p,"PNG",optimize=True)
def _dark(c, n=34):
    return sh(c, -n)
def _light(c, n=32):
    return sh(c, n)
def _theme(name, base):
    n=name.lower()
    if any(k in n for k in ("glass","crystal","prism")): return "crystal"
    if any(k in n for k in ("ash","ciner","ember","fire")): return "ember"
    if any(k in n for k in ("wood","plank","timber","heartwood")): return "wood"
    if any(k in n for k in ("spirit","verdant","fung","moss","grass","flower","spore")): return "living"
    if any(k in n for k in ("abyss","tide","coral","pearl","vent")): return "tide"
    if any(k in n for k in ("iron","ferro","ore","metal","plate","grate")): return "metal"
    if any(k in n for k in ("rune","resonan","fracture","anchor","seal")): return "arcane"
    if any(k in n for k in ("bone","marrow")): return "bone"
    return "stone"
def _pixel_texture(name, size=32):
    seed=sum((i+1)*ord(c) for i,c in enumerate(name))
    rng=random.Random(seed)
    theme=_theme(name,(90,90,90))
    if theme=="ember": base=(91+seed%23,55+seed%17,48+seed%12)
    elif theme=="crystal": base=(48+seed%25,99+seed%27,126+seed%25)
    elif theme=="living": base=(57+seed%20,89+seed%25,57+seed%15)
    elif theme=="tide": base=(37+seed%20,83+seed%25,102+seed%22)
    elif theme=="metal": base=(75+seed%18,81+seed%18,91+seed%20)
    elif theme=="arcane": base=(63+seed%20,54+seed%18,95+seed%25)
    elif theme=="bone": base=(133+seed%20,119+seed%18,95+seed%20)
    elif theme=="wood": base=(112+seed%25,75+seed%20,43+seed%17)
    else: base=(83+seed%18,78+seed%17,76+seed%17)
    image=Image.new("RGBA",(size,size),(0,0,0,0))
    px=image.load()
    for y in range(size):
        for x in range(size):
            wave=int(7*__import__("math").sin((x/size)*6.283*3+seed%9)
                    +5*__import__("math").cos((y/size)*6.283*2+seed%7))
            noise=rng.randrange(-8,9)
            edge=-8 if x in (0,size-1) or y in (0,size-1) else 0
            px[x,y]=sh(base,wave+noise+edge)+(255,)
    d=ImageDraw.Draw(image)
    d.rectangle((0,0,31,31),outline=_dark(base,42)+(255,))
    d.line((1,1,30,1),fill=_light(base,45)+(255,))
    d.line((1,1,1,30),fill=_light(base,25)+(255,))
    d.line((2,30,30,30),fill=_dark(base,42)+(255,))
    if theme=="ember":
        for _ in range(4):
            x=rng.randrange(5,28); y=rng.randrange(5,28)
            points=[(x,y),(x+rng.choice((-3,-2,2,3)),y+4),(x+rng.choice((-4,3)),y+7),(x+rng.choice((-3,3)),y+11)]
            d.line(points,fill=(31,25,29,255),width=3)
            d.line(points,fill=(214,91+rng.randrange(30),48,255),width=1)
            d.point((x,y),fill=(255,201,111,255))
        for _ in range(18):
            x,y=rng.randrange(2,30),rng.randrange(2,30)
            d.point((x,y),fill=(255,169,83,255) if rng.random()<.45 else (40,31,32,255))
    elif theme=="crystal":
        for x,y in ((7,7),(23,8),(12,23),(25,25)):
            d.polygon(((x,y-5),(x+3,y-1),(x+2,y+4),(x-2,y+5),(x-4,y)),fill=(35,82,113,255))
            d.line((x,y-4,x-2,y+2),fill=(174,239,255,255),width=2)
            d.line((x,y-4,x+3,y-1),fill=(104,198,224,255),width=1)
        d.line((3,27,14,8,18,14,28,3),fill=(194,248,255,255),width=1)
        for x,y in ((5,5),(27,16),(17,27)): d.point((x,y),fill=(255,255,255,255))
    elif theme=="living":
        for _ in range(4):
            x,y=rng.randrange(4,26),rng.randrange(4,26)
            d.line((x,y,x+2,y-3,x+5,y-4),fill=(31,69,47,255),width=2)
            d.line((x+2,y-3,x+5,y-2),fill=(146,188,87,255),width=1)
            d.ellipse((x+4,y-5,x+8,y-1),fill=(130,174,83,255))
        for _ in range(24):
            x,y=rng.randrange(2,30),rng.randrange(2,30)
            d.point((x,y),fill=(183,207,111,255) if rng.random()<.55 else (34,67,43,255))
    elif theme=="tide":
        for y in (7,15,23):
            d.arc((-8,y-6,23,y+9),180,350,fill=(118,201,200,255),width=2)
            d.arc((10,y-4,40,y+10),185,350,fill=(24,59,84,255),width=2)
        for x,y in ((7,7),(22,12),(14,25),(26,24)):
            d.ellipse((x-2,y-2,x+2,y+2),fill=(68,148,157,255),outline=(152,225,216,255))
    elif theme=="metal":
        d.line((4,7,27,7),fill=(171,186,198,255),width=1)
        d.line((4,8,27,8),fill=(43,49,60,255),width=1)
        for x,y in ((5,5),(26,5),(5,26),(26,26)):
            d.ellipse((x-1,y-1,x+1,y+1),fill=(29,33,43,255),outline=(190,190,177,255))
        for _ in range(5):
            x,y=rng.randrange(4,27),rng.randrange(10,27)
            d.line((x,y,x+rng.randrange(2,6),y-rng.randrange(1,4)),fill=(150,163,173,255),width=1)
    elif theme=="arcane":
        d.polygon(((16,3),(27,16),(16,28),(4,16)),outline=(162,142,242,255),fill=(42,35,76,80))
        d.ellipse((11,11,21,21),outline=(211,191,255,255),width=1)
        d.line((16,5,16,27),fill=(190,168,255,255),width=1)
        d.line((5,16,27,16),fill=(119,222,234,255),width=1)
        d.polygon(((16,10),(19,16),(16,22),(13,16)),fill=(211,248,255,255))
        for x,y in ((4,4),(27,4),(4,27),(27,27)): d.point((x,y),fill=(238,218,255,255))
    elif theme=="bone":
        for _ in range(5):
            x,y=rng.randrange(4,27),rng.randrange(4,27)
            d.ellipse((x-2,y-3,x+2,y+3),outline=(93,82,72,255),fill=(178,158,126,255))
            d.point((x-1,y-2),fill=(235,218,179,255))
        d.line((4,25,14,17,25,5),fill=(220,203,166,255),width=2)
    elif theme=="wood":
        for y in (5,10,17,23,28):
            offset=rng.randrange(-2,3)
            d.line((2,y,29,y+offset),fill=(52,52,40,255),width=1)
            d.line((2,y+1,29,y+offset+1),fill=(151,118,74,255),width=1)
        d.ellipse((12,11,20,18),outline=(53,47,37,255),width=1)
        d.ellipse((14,12,18,16),outline=(171,136,85,255),width=1)
    else:
        for _ in range(28):
            x,y=rng.randrange(2,30),rng.randrange(2,30)
            d.rectangle((x,y,x+rng.choice((0,1,2)),y+rng.choice((0,1))),fill=sh(base,rng.choice((-32,-20,18,30)))+(255,))
        if "brick" in name or "tile" in name:
            for y in (10,21):
                d.line((1,y,30,y),fill=(36,37,43,255),width=2)
                d.line((1,y-1,30,y-1),fill=_light(base,24)+(255,),width=1)
            d.line((15,1,15,10),fill=(40,39,43,255),width=2)
            d.line((8,11,8,21),fill=(40,39,43,255),width=2)
            d.line((23,22,23,30),fill=(40,39,43,255),width=2)
    if any(k in name for k in ("ore","cluster","vent","growth")):
        for _ in range(5):
            x,y=rng.randrange(4,28),rng.randrange(4,28)
            gem=(232,151,80,255) if theme in ("ember","metal") else (137,231,243,255)
            d.polygon(((x,y-3),(x+2,y-1),(x+1,y+2),(x-2,y+2),(x-3,y-1)),fill=_dark(gem[:3],45)+(255,))
            d.line((x,y-2,x+1,y),fill=gem,width=1)
    return image
ANIMATED_BLOCKS={"emberglass_block","prism_cluster","spirit_moss","fungal_growth","abyssal_vent","resonant_stone","rune_seal_block"}
ANIMATED_ITEMS={"prism_core","spirit_essence_vial","void_fragment","awakening_ember"}
def save_animated(name,image,path,frames=4):
    theme=_theme(name,(90,90,90))
    glow={"ember":(255,180,83,255),"crystal":(210,250,255,255),"living":(193,239,129,255),
          "tide":(132,240,226,255),"metal":(238,214,151,255),"arcane":(213,185,255,255)}.get(theme,(231,221,181,255))
    stack=Image.new("RGBA",(image.width,image.height*frames),(0,0,0,0))
    seed=sum((i+1)*ord(c) for i,c in enumerate(name))
    for frame_index in range(frames):
        frame=image.copy()
        d=ImageDraw.Draw(frame)
        pulse=((frame_index*7+seed)%19)
        x=5+(frame_index*7+seed)%22
        y=5+(frame_index*11+seed//3)%22
        d.ellipse((x-2,y-2,x+2,y+2),outline=glow,width=1)
        d.point((x,y),fill=(255,255,246,255))
        d.point((31-x,(y+frame_index*3)%30),fill=glow)
        d.line((4+frame_index*5,26,7+frame_index*5,23),fill=glow,width=1)
        if theme in ("crystal","arcane"):
            d.line((x,y-4,x,y+4),fill=(glow[0],glow[1],glow[2],150),width=1)
        elif theme=="ember":
            d.point(((x+3)%31,(y+5)%31),fill=(255,220,138,255))
            d.point(((x+8)%31,(y+1)%31),fill=(251,102,48,255))
        elif theme=="living":
            d.point(((x+5)%31,(y+7)%31),fill=(205,239,133,255))
        stack.alpha_composite(frame,(0,frame_index*image.height))
    save(stack,path)
    metadata={"animation":{"frametime":8,"frames":[{"index":i,"time":8} for i in range(frames)]}}
    Path(str(path)+".mcmeta").write_text(json.dumps(metadata,indent=2)+"\n",encoding="utf-8")
def block_tex(name,path):
    image=_pixel_texture(name,32)
    if name in ANIMATED_BLOCKS:
        save_animated(name,image,path)
    else:
        save(image,path)
def item_tex(name,path):
    seed=sum((i+1)*ord(c) for i,c in enumerate(name))
    rng=random.Random(seed)
    image=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(image)
    light=(255,237,183,255); dark=(20,23,35,255)
    base=(102+seed%90,75+seed*3%110,88+seed*7%120)
    def jewel(cx=16,cy=15):
        d.polygon(((cx,cy-13),(cx+9,cy-5),(cx+7,cy+8),(cx,cy+13),(cx-8,cy+7),(cx-10,cy-5)),fill=dark)
        d.polygon(((cx,cy-10),(cx+7,cy-4),(cx+5,cy+6),(cx,cy+10),(cx-6,cy+5),(cx-7,cy-4)),fill=base+(255,))
        d.polygon(((cx,cy-9),(cx+4,cy-4),(cx,cy+3),(cx-3,cy-3)),fill=_light(base,65)+(255,))
        d.line((cx-6,cy+5,cx,cy+10,cx+5,cy+6),fill=light,width=1)
        d.polygon(((cx-6,cy-4),(cx-1,cy-8),(cx+1,cy-5),(cx-3,cy+1)),fill=_dark(base,28)+(255,))
        d.line((cx+1,cy-7,cx+5,cy-3,cx+3,cy+3),fill=_light(base,28)+(255,),width=1)
        d.point((cx-1,cy-7),fill=(255,255,245,255))
        d.point((cx+5,cy+5),fill=_dark(base,48)+(255,))
    if any(k in name for k in ("ingot","refined","plate")):
        d.polygon(((5,10),(22,5),(28,9),(25,22),(9,27),(4,22)),fill=dark)
        d.polygon(((6,10),(22,7),(25,10),(22,20),(9,24),(7,21)),fill=base+(255,))
        d.line((7,11,21,8,23,10),fill=_light(base,70)+(255,),width=2)
        d.line((9,22,22,18),fill=_dark(base,55)+(255,),width=2)
    elif any(k in name for k in ("vial","potion")):
        d.rectangle((12,5,19,9),fill=(173,190,197,255),outline=dark)
        d.polygon(((11,10),(20,10),(23,23),(19,28),(11,28),(8,23)),fill=dark)
        d.polygon(((12,12),(19,12),(21,22),(18,26),(12,26),(10,22)),fill=base+(255,))
        d.rectangle((12,17,19,19),fill=_light(base,45)+(255,))
        d.line((13,13,14,16),fill=(255,255,255,255),width=2)
    elif any(k in name for k in ("fork","chime","tuning")):
        d.line((16,10,16,27),fill=dark,width=5)
        d.line((16,11,16,26),fill=base+(255,),width=2)
        d.line((8,4,8,15,16,19,24,15,24,4),fill=dark,width=5)
        d.line((9,5,9,14,16,17,23,14,23,5),fill=_light(base,45)+(255,),width=2)
    elif any(k in name for k in ("seed","spore","pearl")):
        d.ellipse((6,5,26,27),fill=dark)
        d.ellipse((8,6,24,25),fill=base+(255,))
        d.ellipse((10,8,17,16),fill=_light(base,75)+(255,))
        d.arc((10,10,23,24),200,330,fill=(255,255,240,255),width=2)
        d.line((16,24,20,19),fill=_dark(base,45)+(255,),width=2)
    elif any(k in name for k in ("fang","shard","fragment","scale")):
        d.polygon(((17,2),(24,14),(21,24),(15,30),(12,19),(8,13)),fill=dark)
        d.polygon(((17,4),(22,14),(19,23),(15,26),(13,18),(10,13)),fill=base+(255,))
        d.polygon(((17,5),(19,14),(15,20),(13,14)),fill=_light(base,70)+(255,))
        d.line((15,24,19,15),fill=light,width=1)
    elif any(k in name for k in ("seal","sigil","token","rune")):
        d.polygon(((16,2),(28,9),(28,23),(16,30),(4,23),(4,9)),fill=dark)
        d.polygon(((16,5),(25,10),(25,21),(16,27),(7,21),(7,10)),fill=base+(255,))
        d.ellipse((10,10,22,22),outline=light,width=2)
        d.line((16,7,16,25),fill=light,width=1); d.line((8,16,24,16),fill=light,width=1)
        d.polygon(((16,10),(20,16),(16,22),(12,16)),fill=_light(base,62)+(255,))
    else:
        jewel()
        if "core" in name:
            d.ellipse((12,11,20,19),outline=(255,249,216,255),width=1)
            d.line((16,4,16,26),fill=(255,245,197,255),width=1)
    for _ in range(4):
        x,y=rng.choice(((5,7),(26,7),(5,25),(26,24)))
        d.point((x,y),fill=light)
    if name in ANIMATED_ITEMS:
        save_animated(name,image,path)
    else:
        save(image,path)
def skin_tex(name,palette,index,path):
    skin,hair,cloth,dark,accent=palette
    rng=random.Random(sum((i+1)*ord(c) for i,c in enumerate(name)))
    skin_shadow=sh(skin,-34); skin_light=sh(skin,24)
    hair_light=sh(hair,38); cloth_light=sh(cloth,32); cloth_shadow=sh(cloth,-30)
    accent_light=sh(accent,42); accent_dark=sh(accent,-52)
    image=Image.new("RGBA",(64,64),(0,0,0,0)); d=ImageDraw.Draw(image)
    def rect(box,color): d.rectangle(box,fill=color+(255,))
    def line(points,color,width=1): d.line(points,fill=color+(255,),width=width)
    def texture_box(box,base):
        x1,y1,x2,y2=box
        for y in range(y1,y2+1):
            for x in range(x1,x2+1):
                if (x*3+y*5+index)%7==0: d.point((x,y),fill=sh(base,16)+(255,))
                elif (x+y+index)%11==0: d.point((x,y),fill=sh(base,-17)+(255,))
    # Head base, face, neck and layered hair.
    rect((8,0,15,7),hair); rect((0,8,7,15),skin_shadow); rect((8,8,15,15),skin)
    rect((16,8,23,15),skin_shadow); rect((24,8,31,15),skin_light)
    rect((8,8,15,9),hair); rect((8,7,15,7),hair_light)
    rect((9,10,10,10),dark); rect((13,10,14,10),dark)
    rect((9,11,9,11),accent); rect((14,11,14,11),accent)
    rect((11,12,12,13),skin_shadow); rect((10,14,13,14),skin_shadow)
    rect((8,8,15,8),hair); rect((40,8,47,15),hair)
    rect((40,8,47,9),hair_light); rect((40,14,47,15),dark)
    if index==0:
        rect((9,6,10,9),hair_light); rect((13,5,14,9),hair_light)
    elif index==1:
        rect((8,8,9,15),hair); rect((14,8,15,15),hair); rect((41,10,42,14),hair_light)
    elif index==2:
        rect((8,7,15,8),hair_light); rect((10,5,11,9),hair); rect((42,8,45,9),accent_dark)
    else:
        rect((8,8,15,10),dark); rect((9,9,14,10),accent); rect((42,10,45,12),accent_light)
    # Torso and back.
    rect((20,20,27,31),cloth); rect((32,20,39,31),cloth_shadow)
    rect((20,16,27,19),skin); rect((28,16,35,19),skin_shadow)
    rect((22,20,25,21),skin_shadow); rect((20,22,27,23),cloth_light)
    texture_box((20,24,27,30),cloth)
    rect((21,24,21,29),cloth_shadow); rect((26,24,26,29),cloth_shadow)
    rect((23,24,24,29),dark); rect((23,25,24,26),accent)
    rect((20,30,27,31),dark); rect((32,20,39,22),cloth_light)
    line((33,24,38,28),accent_light,1); line((33,28,38,24),accent_dark,1)
    # Waist sash, insignia and tailoring.
    rect((20,29,27,30),accent); rect((22,28,25,30),accent_light)
    rect((23,29,24,30),dark); rect((21,31,26,31),dark)
    # Arms and arm guards.
    rect((44,20,47,31),cloth); rect((40,20,43,31),cloth_shadow)
    rect((44,16,47,19),cloth_light); rect((40,16,43,19),cloth)
    rect((44,23,47,24),accent); rect((40,23,43,24),accent_dark)
    rect((44,29,47,31),skin); rect((40,29,43,31),skin_shadow)
    texture_box((44,25,47,28),cloth)
    rect((36,52,39,63),cloth); rect((32,52,35,63),cloth_shadow)
    rect((36,48,39,51),cloth_light); rect((32,48,35,51),cloth)
    rect((36,56,39,57),accent); rect((32,56,35,57),accent_dark)
    rect((36,61,39,63),skin); rect((32,61,35,63),skin_shadow)
    # Legs, boots and knee guards.
    rect((20,52,23,63),dark); rect((16,52,19,63),cloth_shadow)
    rect((20,48,23,51),cloth_light); rect((16,48,19,51),cloth)
    rect((20,56,23,58),accent); rect((16,56,19,58),accent_dark)
    rect((20,61,23,63),skin); rect((16,61,19,63),skin_shadow)
    rect((0,20,3,31),cloth_shadow); rect((4,20,7,31),cloth)
    rect((4,16,7,19),cloth_light); rect((0,16,3,19),cloth)
    rect((0,29,7,31),dark); rect((1,29,6,30),accent)
    # Head overlay, shoulder mantle and outer armor details.
    rect((40,8,47,15),hair); rect((40,8,47,9),hair_light)
    rect((40,13,47,15),dark if index!=3 else accent_dark)
    rect((41,10,42,11),accent); rect((45,10,46,11),accent)
    rect((40,20,47,21),cloth_light); rect((40,22,41,27),accent_dark)
    rect((46,22,47,27),accent_light); rect((40,28,47,30),dark)
    rect((32,36,39,47),cloth_shadow); rect((20,36,27,47),cloth)
    texture_box((20,36,27,46),cloth)
    rect((20,36,27,37),cloth_light); rect((20,45,27,46),accent)
    rect((22,38,25,42),dark); rect((23,39,24,41),accent_light)
    rect((32,36,39,38),accent); rect((34,39,37,44),dark)
    rect((35,40,36,43),accent_light)
    # Species visual signatures.
    low=name.lower()
    theme=_theme(name,cloth)
    if "hybrid" in low:
        rect((8,10,11,15),skin_light); rect((12,10,15,15),skin_shadow)
        rect((20,24,23,29),accent); rect((24,24,27,29),accent_light)
        line((21,25,26,28),accent_dark,1)
    if theme=="ember":
        line((8,12,10,14,12,12,14,14),accent,1)
        rect((22,24,22,27),accent_light); rect((25,26,25,29),accent_dark)
        rect((42,22,43,24),accent); rect((46,25,47,27),accent_light)
    elif theme=="crystal":
        d.polygon(((11,8),(13,10),(11,13),(9,10)),fill=accent_light+(255,))
        rect((23,25,24,27),accent_light); rect((34,40,36,42),accent_light)
        line((41,22,43,24,45,22),accent_light,1)
    elif theme=="living":
        line((8,12,10,10,12,12,14,10),accent,1)
        rect((21,25,22,27),accent_light); rect((25,26,26,28),accent)
        d.ellipse((34,39,37,42),outline=accent_light,width=1)
    elif theme=="tide":
        line((9,13,11,11,13,13,15,11),accent_light,1)
        rect((22,25,25,26),accent); rect((41,24,42,27),accent_light)
        d.arc((33,38,38,44),190,350,fill=accent_light+(255,),width=1)
    elif theme=="metal":
        rect((20,22,21,27),accent_light); rect((26,22,27,27),accent_dark)
        for x,y in ((21,22),(26,22),(41,22),(46,22)): d.point((x,y),fill=(225,228,221,255))
    elif theme=="arcane":
        d.polygon(((12,9),(14,12),(12,15),(10,12)),fill=accent_light+(255,))
        line((22,24,24,26,26,24),accent_light,1)
        rect((34,40,37,43),accent_light)
    elif theme=="bone":
        line((9,12,11,10,13,12,15,10),accent_light,1)
        rect((22,25,25,27),accent_light); rect((42,24,45,26),accent_dark)
    elif theme=="wood":
        line((21,25,23,23,25,25),accent_light,1)
        line((33,27,35,29,37,27),accent_dark,1)
    # Distinct details for each visual slot.
    if index==0:
        rect((21,22,22,23),accent_light); rect((25,22,26,23),accent_light)
        line((21,34,26,34),accent,1)
    elif index==1:
        rect((20,20,22,22),accent_light); rect((25,20,27,22),accent_light)
        rect((21,25,26,26),accent_dark); rect((22,27,25,28),accent_light)
        line((40,21,47,21),accent_light,1)
    elif index==2:
        line((20,24,27,24),accent_light,1); line((20,27,27,27),accent_dark,1)
        rect((34,40,37,43),accent_light); rect((41,24,46,25),accent)
    else:
        rect((8,10,15,11),accent_dark); rect((9,12,14,13),accent_light)
        d.polygon(((23,22),(26,25),(23,28),(20,25)),fill=accent_light+(255,))
        rect((40,22,47,23),accent_light); rect((40,28,47,29),accent)
        for x,y in ((21,21),(26,21),(21,30),(26,30)): d.point((x,y),fill=(255,250,223,255))
    # Hybrid visual split, mutation marks and character-specific ornaments.
    if "hybrid" in low:
        for y in range(10,16):
            d.point((11,y),fill=accent_light+(255,))
            d.point((12,y),fill=skin_shadow+(255,))
        line((20,23,27,28),accent_light,1)
    if any(k in low for k in ("mentor","oracle","scholar")):
        line((8,10,15,10),accent_light,2)
        rect((21,20,26,21),accent_light); rect((23,22,24,24),accent)
    if any(k in low for k in ("regent","oni","crowned","warden")):
        rect((9,8,14,9),accent_dark); rect((10,6,13,7),accent)
        rect((22,23,25,25),accent_light)
    if "azure_veil_mentor" in low:
        rect((8,10,15,12),dark); rect((9,10,14,10),accent_light)
        rect((22,24,25,26),accent_light)
    if "crimson_curse_regent" in low:
        rect((9,10,10,14),accent); rect((13,10,14,14),accent)
        rect((21,24,22,28),accent_light); rect((25,24,26,28),accent_light)
    # A restrained pixel highlight makes every skin read as a crafted garment.
    for x,y in ((20,20),(27,20),(20,31),(27,31),(44,20),(47,20),(36,52),(39,52)):
        d.point((x,y),fill=accent_light+(255,))
    save(image,path)
def make_pack_icon(path):
    image=Image.new("RGBA",(128,128),(8,13,26,255))
    d=ImageDraw.Draw(image)
    for r in range(58,4,-1):
        t=(58-r)/58
        c=(int(11+18*t),int(24+42*t),int(42+72*t))
        d.ellipse((64-r,64-r,64+r,64+r),fill=c+(255,))
    d.ellipse((17,17,111,111),outline=(79,214,213,255),width=3)
    d.ellipse((25,25,103,103),outline=(47,114,169,255),width=2)
    d.polygon(((64,15),(94,45),(64,113),(34,45)),fill=(20,42,71,255),outline=(137,235,255,255))
    d.polygon(((64,23),(85,47),(64,94),(43,47)),fill=(51,137,170,255),outline=(213,251,255,255))
    d.polygon(((64,27),(75,47),(64,68),(53,47)),fill=(164,246,239,255))
    d.line((64,16,64,112),fill=(240,255,230,255),width=2)
    d.line((33,64,95,64),fill=(255,219,145,255),width=2)
    for angle in range(0,360,45):
        import math
        x=int(64+48*math.cos(math.radians(angle)))
        y=int(64+48*math.sin(math.radians(angle)))
        d.ellipse((x-2,y-2,x+2,y+2),fill=(255,222,151,255))
    d.ellipse((60,60,68,68),fill=(255,249,211,255))
    path.parent.mkdir(parents=True,exist_ok=True)
    image.save(path,"PNG",optimize=True)
def generate_resource_pack(pack_dir,mod_dir,archive):
    pack_dir,mod_dir,archive=Path(pack_dir),Path(mod_dir),Path(archive)
    for p in (pack_dir,mod_dir):
        if p.exists(): shutil.rmtree(p)
        p.mkdir(parents=True,exist_ok=True)
    (pack_dir/"pack.mcmeta").write_text(json.dumps({"pack":{"pack_format":15,"description":"OriginalVerse 0.3.0 — expanded RPG, HD textures, player phenotypes and world structures"}},ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
    make_pack_icon(pack_dir/"pack.png")
    (pack_dir/"README.txt").write_text("OriginalVerse 0.3.0 Resource Pack — Minecraft Java 1.20.1\nEnable this pack alongside GeckoLib 4.8.6 and the OriginalVerse mod.\nIncludes species and hybrid skins, NPC and creature textures, material-aware blocks/items and GeckoLib HD model UVs.\n\n48 material-aware block textures, 24 individually designed item icons, 224 character/NPC skins and 24 creature textures.\nBlocks use distinct ember, crystal, living, tide, metal, arcane, bone and stone surface languages.\nPlayer skins are currently selectable cosmetics after the character renderer integration. NPC skins are prepared for entity renderers.\nAll artwork is original and generated specifically for OriginalVerse.\n",encoding="utf-8")
    def putjson(path,data):
        path.parent.mkdir(parents=True,exist_ok=True); path.write_text(json.dumps(data,indent=2)+"\n",encoding="utf-8")
    catalog_root=Path(__file__).resolve().parents[1]/"data"/"catalogs"
    runtime_catalogs=mod_dir/"data/originalverse/catalogs"
    runtime_catalogs.mkdir(parents=True,exist_ok=True)
    for filename in ("species.json","classes.json","professions.json","hybrid_compatibility.json","creatures.json","npcs.json","structures.json"):
        shutil.copy2(catalog_root/filename,runtime_catalogs/filename)
    putjson(runtime_catalogs/"skin_variants.json",{"species":PLAYER_ORIGINS,"hybrids":PLAYER_HYBRIDS})
    for block in BLOCK_TEXTURES:
        tex=pack_dir/"assets/originalverse/textures/block"/(block+".png"); block_tex(block,tex)
        dest=mod_dir/"assets/originalverse/textures/block"/(block+".png"); dest.parent.mkdir(parents=True,exist_ok=True); shutil.copy2(tex,dest)
        if Path(str(tex)+".mcmeta").is_file(): shutil.copy2(Path(str(tex)+".mcmeta"),Path(str(dest)+".mcmeta"))
        putjson(mod_dir/"assets/originalverse/models/block"/(block+".json"),{"parent":"minecraft:block/cube_all","textures":{"all":"originalverse:block/"+block}})
        putjson(mod_dir/"assets/originalverse/blockstates"/(block+".json"),{"variants":{"":{"model":"originalverse:block/"+block}}})
        putjson(mod_dir/"assets/originalverse/models/item"/(block+".json"),{"parent":"originalverse:block/"+block})
        putjson(mod_dir/"data/originalverse/loot_tables/blocks"/(block+".json"),{"type":"minecraft:block","pools":[{"rolls":1,"entries":[{"type":"minecraft:item","name":"originalverse:"+block}],"conditions":[{"condition":"minecraft:survives_explosion"}]}]})
    for item in ITEM_TEXTURES:
        tex=pack_dir/"assets/originalverse/textures/item"/(item+".png"); item_tex(item,tex)
        dest=mod_dir/"assets/originalverse/textures/item"/(item+".png"); dest.parent.mkdir(parents=True,exist_ok=True); shutil.copy2(tex,dest)
        if Path(str(tex)+".mcmeta").is_file(): shutil.copy2(Path(str(tex)+".mcmeta"),Path(str(dest)+".mcmeta"))
        putjson(mod_dir/"assets/originalverse/models/item"/(item+".json"),{"parent":"minecraft:item/generated","textures":{"layer0":"originalverse:item/"+item}})
    for category,catalog in (("player",PLAYER_ORIGINS),("player",PLAYER_HYBRIDS),("npc",NPC_ARCHETYPES)):
        for archetype,variants in catalog.items():
            if category=="player" and archetype in PLAYER_ORIGINS: palette=P[archetype]
            elif category=="player":
                a,b=archetype.split("_",1); palette=tuple(mix(P[a][i],P[b][i],0.5) for i in range(5))
            elif archetype=="azure_veil_mentor":
                palette=((224,205,186),(238,242,250),(27,37,61),(7,12,24),(65,190,255))
            elif archetype=="crimson_curse_regent":
                palette=((211,157,130),(220,113,137),(39,22,31),(12,8,15),(234,55,77))
            elif archetype=="storm_oracle":
                palette=((217,190,160),(57,111,139),(32,52,68),(10,21,30),(113,231,224))
            elif archetype=="void_crowned":
                palette=((181,164,184),(54,35,76),(35,28,50),(7,6,16),(190,115,255))
            else:
                r=random.Random(sum(map(ord,archetype)))
                palette=((185+r.randrange(-25,26),155+r.randrange(-25,26),132+r.randrange(-25,26)),(45+r.randrange(65),32+r.randrange(70),40+r.randrange(70)),(55+r.randrange(100),50+r.randrange(100),55+r.randrange(100)),(18+r.randrange(30),18+r.randrange(30),23+r.randrange(30)),(150+r.randrange(100),105+r.randrange(110),80+r.randrange(130)))
            for i,variant in enumerate(variants):
                fn=(archetype+"_"+variant+".png") if category=="npc" or archetype in PLAYER_ORIGINS else ("hybrid_"+archetype+"_"+variant+".png")
                out=pack_dir/"assets/originalverse/textures/entity"/category/fn; skin_tex(fn,palette,i,out)
                if category in ("player","npc"):
                    dest=mod_dir/"assets/originalverse/textures/entity"/category/fn
                    dest.parent.mkdir(parents=True,exist_ok=True); shutil.copy2(out,dest)

    creature_catalog = json.loads((catalog_root/"creatures.json").read_text(encoding="utf-8"))
    creature_palettes = {
        "cinerary":((180,138,112),(40,28,29),(106,55,43),(28,24,27),(255,124,53)),
        "crystal":((195,214,226),(35,63,83),(68,135,167),(24,45,65),(139,244,255)),
        "fungal":((180,164,143),(54,77,54),(107,132,73),(36,56,40),(204,223,121)),
        "aquatic":((148,186,194),(22,64,78),(45,121,143),(18,46,62),(99,225,221)),
        "metallic":((172,169,157),(39,44,52),(94,105,113),(24,29,37),(230,173,98)),
        "spiritual":((190,184,207),(42,37,71),(91,81,135),(21,20,43),(187,158,255)),
        "dimensional":((158,148,183),(28,23,52),(83,54,127),(15,12,34),(207,119,255)),
        "verdant":((172,174,130),(38,70,47),(79,124,61),(23,43,33),(182,232,119)),
        "aerial":((194,205,209),(47,65,83),(103,146,173),(27,43,63),(170,230,255)),
        "radiant":((226,214,174),(75,69,47),(177,153,88),(39,38,31),(255,242,171)),
        "draconic":((193,142,110),(47,29,26),(130,72,45),(28,21,21),(255,172,67)),
        "resonance":((192,178,208),(50,43,84),(104,91,160),(25,21,48),(191,170,255))
    }
    for creature in creature_catalog:
        palette=creature_palettes.get(creature["type"],creature_palettes["spiritual"])
        name=creature["id"]
        out=pack_dir/"assets/originalverse/textures/entity/creature"/(name+".png")
        skin_tex(name,palette,sum(map(ord,name))%4,out)
        dest=mod_dir/"assets/originalverse/textures/entity/creature"/(name+".png")
        dest.parent.mkdir(parents=True,exist_ok=True); shutil.copy2(out,dest)

    npc_model_catalog = json.loads((Path(__file__).resolve().parents[1]/"data"/"catalogs"/"npcs.json").read_text(encoding="utf-8"))
    generate_gecko_assets(pack_dir, mod_dir, creature_catalog, npc_model_catalog)
    generate_worldgen_assets(mod_dir)

    lang={"itemGroup.originalverse.main":"OriginalVerse"}
    lang.update({
        "key.categories.originalverse":"OriginalVerse",
        "key.originalverse.open_character":"Open character selection",
        "key.originalverse.toggle_hud":"Toggle OriginalVerse HUD",
        "key.originalverse.technique_three":"Technique III",
        "key.originalverse.awakening":"Awakening",
        "hud.originalverse.open":"K  Character",
        "screen.originalverse.character.title":"Character creation",
        "screen.originalverse.character.subtitle":"Choose your ancestry, class and profession",
        "screen.originalverse.primary_species":"Species",
        "screen.originalverse.primary_lineage":"Lineage",
        "screen.originalverse.form":"Origin",
        "screen.originalverse.secondary_species":"Second species",
        "screen.originalverse.secondary_lineage":"Second lineage",
        "screen.originalverse.phenotype":"Hybrid look",
        "screen.originalverse.class":"Class",
        "screen.originalverse.profession":"Profession",
        "screen.originalverse.energy_discipline":"Energy discipline",
        "screen.originalverse.form.pure":"Pure lineage",
        "screen.originalverse.form.hybrid":"Hybrid lineage",
        "screen.originalverse.save":"Save character",
        "screen.originalverse.cancel":"Cancel"
    })
    labels={b:b.replace("_"," ").title() for b in BLOCK_TEXTURES}
    item_labels={i:i.replace("_"," ").title() for i in ITEM_TEXTURES}
    for k,v in labels.items(): lang["block.originalverse."+k]=v
    for k,v in item_labels.items(): lang["item.originalverse."+k]=v
    putjson(mod_dir/"assets/originalverse/lang/en_us.json",lang)
    pt={"itemGroup.originalverse.main":"OriginalVerse"}
    pt.update({
        "key.categories.originalverse":"OriginalVerse",
        "key.originalverse.open_character":"Abrir seleção de personagem",
        "key.originalverse.toggle_hud":"Alternar HUD do OriginalVerse",
        "key.originalverse.technique_three":"Técnica III",
        "key.originalverse.awakening":"Despertar",
        "hud.originalverse.open":"K  Personagem",
        "screen.originalverse.character.title":"Criação de personagem",
        "screen.originalverse.character.subtitle":"Escolha sua ascendência, classe e profissão",
        "screen.originalverse.primary_species":"Espécie",
        "screen.originalverse.primary_lineage":"Linhagem",
        "screen.originalverse.form":"Origem",
        "screen.originalverse.secondary_species":"Segunda espécie",
        "screen.originalverse.secondary_lineage":"Segunda linhagem",
        "screen.originalverse.phenotype":"Aparência híbrida",
        "screen.originalverse.class":"Classe",
        "screen.originalverse.profession":"Profissão",
        "screen.originalverse.energy_discipline":"Disciplina energética",
        "screen.originalverse.form.pure":"Linhagem pura",
        "screen.originalverse.form.hybrid":"Linhagem híbrida",
        "screen.originalverse.save":"Salvar personagem",
        "screen.originalverse.cancel":"Cancelar"
    })
    pt_blocks={"ashstone":"Pedra de Cinzas","cinerite_ore":"Minério Cinerário","emberglass_block":"Vidro de Brasas","spirit_soil":"Solo Espiritual","fungal_stone":"Pedra Fúngica","crystal_slate":"Ardósia Cristalina","abyssal_rock":"Rocha Abissal","ferrous_ore":"Minério Ferroso","rune_bricks":"Tijolos Rúnicos","weathered_bone":"Osso Desgastado","resonant_stone":"Pedra Ressonante","tide_coralstone":"Coral Abissal","verdant_heartwood":"Cerne Verde"}
    for k,v in labels.items(): pt["block.originalverse."+k]=pt_blocks.get(k,v)
    pt_items={"cinerary_core":"Núcleo Cinerário","cinerary_shard":"Fragmento Cinerário","spirit_shard":"Fragmento Espiritual","rune_seal":"Selo Rúnico","prism_fragment":"Fragmento Prismático","abyssal_pearl":"Pérola Abissal","ferrous_ingot":"Lingote Ferroso","resonant_chime":"Sino Ressonante","mycelium_spore":"Esporo Miceliano","lineage_token":"Token de Linhagem","hybrid_sigil":"Sigilo Híbrido","awakening_ember":"Brasa do Despertar"}
    for k,v in item_labels.items(): pt["item.originalverse."+k]=pt_items.get(k,v)
    putjson(mod_dir/"assets/originalverse/lang/pt_br.json",pt)
    putjson(mod_dir/"pack.mcmeta",{"pack":{"pack_format":15,"description":"OriginalVerse 0.3.0 — Living Realms RPG pack"}})
    archive.parent.mkdir(parents=True,exist_ok=True)
    if archive.exists(): archive.unlink()
    with zipfile.ZipFile(archive,"w",zipfile.ZIP_DEFLATED,compresslevel=9) as z:
        for p in sorted(pack_dir.rglob("*")):
            if p.is_file(): z.write(p,p.relative_to(pack_dir).as_posix())
    total=len(BLOCK_TEXTURES)+len(ITEM_TEXTURES)+sum(map(len,PLAYER_ORIGINS.values()))+sum(map(len,PLAYER_HYBRIDS.values()))+sum(map(len,NPC_ARCHETYPES.values()))+len(creature_catalog)
    print("Generated %d textures: %d blocks, %d items, 144 player skins, 80 NPC skins, 24 creature skins"%(total,len(BLOCK_TEXTURES),len(ITEM_TEXTURES)))
def main():
    p=argparse.ArgumentParser(); p.add_argument("--pack-dir",required=True); p.add_argument("--mod-resources",required=True); p.add_argument("--archive",required=True)
    a=p.parse_args(); generate_resource_pack(a.pack_dir,a.mod_resources,a.archive)
if __name__=="__main__": main()
