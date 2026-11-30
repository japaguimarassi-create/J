from pathlib import Path
from PIL import Image, ImageDraw
import random

ROOT = Path("src/main/resources/assets/dbzur/textures")
DIRS = {
    "actors": ROOT / "entity/actors",
    "races": ROOT / "entity/races",
    "faces": ROOT / "entity/faces",
    "hair": ROOT / "entity/hair",
    "portraits": ROOT / "gui/races",
    "base": ROOT / "entity",
}
ERAS = {
    "classic": ("c65a3c", "e7bc56", "4b6f97"),
    "z": ("2b3e5e", "be393a", "d1c7a7"),
    "gt": ("4e325b", "c2803a", "709763"),
    "super": ("375c93", "e0be56", "57c4cf"),
}
RAW = {
    "adaptive_alien":"7baeb8,213a47,3f687d,d7a455,22303a",
    "ancient_oni":"a64c55,2a141e,5b2531,e8ac52,27111b",
    "angel":"dac6e4,3d426c,60689e,e0c676,262b4d",
    "arcosian":"dde4f0,252b49,4c6191,b75cb8,20253e",
    "bio_android":"91b876,19372b,3a6f48,d2b440,142a23",
    "cerealian":"be9170,2e2327,4c4756,ce5e48,1f1c23",
    "demon":"ab6179,2e142b,582751,db5b54,220f22",
    "dragonkin":"80a66f,233629,4c6540,d7ae51,1b2a1f",
    "elite_saiyan":"b88a69,191a22,2b3a53,dcb452,161d2b",
    "frost_demon":"dee8f5,253152,5576b1,b167c1,202946",
    "glind":"97b9db,222d5b,466298,d cbb5a,1b254d",
    "half_saiyan":"c9997c,261f1e,3a4865,dab052,1e1a1d",
    "hera":"a997be,27223e,4d4b70,dcae4f,1d1a30",
    "human":"c1916f,2e221d,bf4634,4a80a9,241a18",
    "kai":"a4bedc,242b5b,4c659e,ddbb5a,1c244c",
    "low_class_saiyan":"b0805f,1f1b1c,403531,c14236,181619",
    "majin":"e093b2,3f1c3b,7a3560,e4bd5c,361632",
    "martial_human":"bd8e6f,302018,c04735,ebcd7f,251916",
    "namekian_clan":"67ae6e,1d4136,63436f,dab354,163128",
    "namekian_warrior":"559b63,17362e,44587e,e0ab4d,112a25",
    "saiyan":"b98766,1c191f,2d3953,e0b452,16151a",
    "spiritual_human":"d2aa8e,342e45,51597e,e1c681,272334",
    "tuffle":"b1ab9d,28323b,506672,bc643e,1e272e",
    "yardratian":"85b29d,232d3c,4c5b6b,c66076,1a2430",
}
RACES = {k: tuple(tuple(bytes.fromhex(v[i:i+6])) for i in range(0,30,6)) for k,v in RAW.items()}
ACTORS = {
    "android_sentinel":"human","arcosian_guard":"arcosian","bio_android_stalker":"bio_android",
    "cerealian_sniper":"cerealian","demon_raider":"demon","galactic_soldier":"human",
    "hera_bounty_hunter":"hera","kai_scholar":"kai","majin_outcast":"majin",
    "namekian_elder":"namekian_clan","saiyan_raider":"low_class_saiyan",
    "saiyan_vanguard_ally":"saiyan","yardratian_mentor":"yardratian",
    "kai_guardian_ally":"glind","namekian_scout_ally":"namekian_warrior",
}
FALLBACKS = {
    "android":"human","android_sentinel":"human","arcosian":"arcosian","arcosian_guard":"arcosian",
    "bio_android_stalker":"bio_android","cerealian_sniper":"cerealian","demon_raider":"demon",
    "galactic_soldier":"human","hera_bounty_hunter":"hera","human":"human","kai_scholar":"kai",
    "majin":"majin","majin_outcast":"majin","namekian":"namekian_warrior",
    "namekian_elder":"namekian_clan","saiyan":"saiyan","saiyan_raider":"low_class_saiyan",
    "yardratian_mentor":"yardratian",
}

def shade(c, f):
    return tuple(max(0,min(255,round(x*f))) for x in c)

def blend(a,b,t=.25):
    return tuple(round(x*(1-t)+y*t) for x,y in zip(a,b))

def paint(im, rect, color, face="front", salt=0):
    x,y,w,h=rect
    if w<=0 or h<=0: return
    f={"top":1.2,"bottom":.58,"left":.84,"right":.7,"back":.64}.get(face,1.0)
    d=ImageDraw.Draw(im)
    d.rectangle((x,y,x+w-1,y+h-1),fill=(*shade(color,f),255))
    if w>2 and h>2:
        d.line((x,y,x+w-1,y),fill=(*shade(color,1.25),255))
        d.line((x,y+h-1,x+w-1,y+h-1),fill=(*shade(color,.52),255))
    if w>4 and h>3:
        d.line((x,y,x,y+h-1),fill=(*shade(color,.68),255))
        d.line((x+w-1,y,x+w-1,y+h-1),fill=(*shade(color,1.12),255))
    rng=random.Random(salt+x*31+y*17+w*7+h)
    for _ in range(min(5,w*h//24)):
        d.point((rng.randrange(x,x+w),rng.randrange(y,y+h)),fill=(*shade(color,rng.choice((.72,.86,1.15,1.22))),255))

def uv(im,u,v,w,h,depth,color,salt=0):
    faces=[((u+depth,v,w,depth),"top"),((u+depth+w,v,w,depth),"bottom"),
           ((u,v+depth,depth,h),"right"),((u+depth,v+depth,w,h),"front"),
           ((u+depth+w,v+depth,depth,h),"left"),((u+2*depth+w,v+depth,w,h),"back")] if depth else [((u,v,w,h),"front")]
    for i,(rect,side) in enumerate(faces):
        paint(im,rect,color,side,salt+i*31)

def face(d,x,y,skin,hair):
    brow=shade(hair,.72); eye=(23,26,34); white=(241,241,226); iris=(83,145,177)
    d.line((x,y+2,x+2,y+2),fill=(*brow,255)); d.line((x+4,y+2,x+6,y+2),fill=(*brow,255))
    for ex in (x+1,x+5):
        d.rectangle((ex-1,y+3,ex+1,y+4),fill=(*eye,255))
        d.point((ex,y+3),fill=(*white,255)); d.point((ex+(1 if ex==x+1 else -1),y+4),fill=(*iris,255))
    d.point((x+4,y+5),fill=(*shade(skin,.62),255)); d.line((x+3,y+6,x+5,y+6),fill=(116,47,57,255))

def era_colors(race, era):
    skin,hair,cloth,accent,dark=RACES[race]
    ecloth,eaccent,metal=(tuple(bytes.fromhex(c[i:i+2] for i in range(0,6,2))) for c in ERAS[era])
    return skin,hair,blend(cloth,ecloth),blend(accent,eaccent),blend(metal,accent,.24),dark

def skin_texture(race,era):
    skin,hair,cloth,accent,metal,dark=era_colors(race,era)
    im=Image.new("RGBA",(64,64),(0,0,0,0)); seed=sum((i+1)*ord(c) for i,c in enumerate(race+era))
    for args in [(0,0,8,8,8,skin),(16,16,8,12,4,cloth),(40,16,4,12,4,skin),(0,16,4,12,4,cloth),(32,48,4,12,4,skin),(16,48,4,12,4,cloth)]:
        uv(im,*args,seed); seed+=11
    d=ImageDraw.Draw(im); face(d,8,8,skin,hair)
    d.rectangle((20,20,27,22),fill=(*shade(cloth,1.18),255))
    d.line((20,23,27,23),fill=(*accent,255)); d.rectangle((23,24,24,27),fill=(*metal,255))
    d.line((20,30,27,30),fill=(*shade(cloth,.5),255))
    if "namekian" in race or race=="dragonkin":
        for x in (44,52): d.line((x,22,x+3,22),fill=(*shade(skin,1.25),255)); d.line((x,26,x+3,26),fill=(*shade(skin,.64),255))
    if race in ("arcosian","frost_demon"):
        d.point((10,12),fill=(*metal,255)); d.point((13,12),fill=(*accent,255))
    if race in ("majin","demon","ancient_oni"):
        d.point((12,8),fill=(*accent,255)); d.point((13,9),fill=(*accent,255))
    if "saiyan" in race:
        d.line((20,24,27,24),fill=(*metal,255)); d.point((23,26),fill=(*accent,255))
    if race in ("bio_android","tuffle","adaptive_alien"):
        for p in ((21,25),(24,26),(26,25),(22,28)): d.point(p,fill=(*shade(accent,1.1),255))
    return im

def portrait(race,era):
    skin,hair,cloth,accent,metal,dark=era_colors(race,era)
    im=Image.new("RGBA",(64,64),(17,24,38,255)); d=ImageDraw.Draw(im)
    d.rectangle((2,2,61,61),outline=(*accent,255),width=2)
    d.polygon([(11,63),(16,43),(48,43),(54,63)],fill=(*cloth,255))
    d.rectangle((19,15,45,44),fill=(*skin,255)); d.rectangle((21,12,43,18),fill=(*shade(skin,1.1),255))
    face(d,23,23,skin,hair)
    if "saiyan" in race or race in ("human","martial_human","spiritual_human","cerealian","tuffle","yardratian"):
        d.polygon([(17,23),(18,10),(24,14),(30,4),(36,14),(43,9),(48,23)],fill=(*hair,255))
        if "saiyan" in race: d.polygon([(19,19),(25,4),(29,14),(36,2),(40,16)],fill=(*shade(hair,1.18),255))
    elif "namekian" in race or race=="dragonkin":
        d.rectangle((21,10,43,16),fill=(*shade(skin,.9),255))
        d.line((31,12,29,2),fill=(*accent,255),width=3); d.line((37,12,40,2),fill=(*accent,255),width=3)
    elif race in ("arcosian","frost_demon"):
        d.polygon([(18,20),(17,8),(25,13),(31,3),(38,13),(47,8),(46,22)],fill=(*shade(skin,.75),255))
        d.rectangle((23,9,41,13),fill=(*metal,255))
    elif race in ("majin","ancient_oni","demon"):
        d.rectangle((20,10,44,18),fill=(*hair,255))
        d.polygon([(20,14),(13,4),(24,12)],fill=(*accent,255)); d.polygon([(42,12),(50,4),(46,17)],fill=(*accent,255))
        if race=="majin": d.line((32,11,34,1),fill=(*skin,255),width=4)
    else: d.polygon([(18,22),(21,8),(28,14),(35,8),(46,22)],fill=(*hair,255))
    if race in ("angel","kai","glind"):
        d.ellipse((23,1,43,9),outline=(*metal,255),width=2); d.line((18,44,46,44),fill=(*metal,255),width=2)
    else: d.rectangle((19,44,45,47),fill=(*accent,255))
    d.rectangle((8,57,56,59),fill=(*shade(accent,.78),255))
    return im

def actor_texture(actor,race,era):
    skin,hair,cloth,accent,metal,dark=era_colors(race,era)
    im=Image.new("RGBA",(128,128),(0,0,0,0)); seed=sum((i+1)*ord(c) for i,c in enumerate(actor+era))
    boxes=[(0,0,8,8,8,skin),(32,0,8,5,7,hair),(16,16,8,12,4,cloth),(40,16,4,12,4,skin),(0,16,4,12,4,cloth),
    (0,64,1,6,1,skin),(5,64,1,6,1,skin),(10,64,2,3,3,skin),(21,64,2,3,3,skin),(32,64,2,3,1,metal),(40,64,2,4,2,metal),
    (49,64,2,7,2,hair),(58,64,3,2,2,skin),(75,100,8,6,1,metal),(95,100,8,8,1,cloth),(116,100,3,3,1,accent),
    (0,76,4,3,6,metal),(22,76,8,2,4,accent),(50,76,6,7,2,hair),(68,76,4,4,5,metal),(87,76,4,4,5,metal),
    (75,90,4,4,5,metal),(94,90,4,4,5,metal),(50,90,2,2,10,skin),(69,64,8,1,8,metal),(0,90,10,13,2,metal),(25,90,10,13,2,metal)]
    for box in boxes: uv(im,*box,seed); seed+=9
    d=ImageDraw.Draw(im); face(d,8,8,skin,hair)
    d.rectangle((20,20,27,22),fill=(*shade(cloth,1.18),255)); d.rectangle((20,23,27,24),fill=(*accent,255))
    d.rectangle((21,25,26,28),fill=(*shade(cloth,.82),255)); d.point((23,26),fill=(*metal,255))
    d.line((20,30,27,30),fill=(*shade(cloth,.5),255))
    if actor.startswith("namekian"):
        d.line((44,22,47,22),fill=(*shade(skin,1.25),255)); d.line((52,22,55,22),fill=(*shade(skin,1.25),255))
    if actor=="bio_android_stalker":
        for p in ((52,78),(54,80),(51,82),(56,78)): d.point(p,fill=(*accent,255))
    return im

def face_decal(nose,mouth,eyes):
    im=Image.new("RGBA",(64,64),(0,0,0,0)); d=ImageDraw.Draw(im)
    forms=[((9,11,11,12),(13,11,15,12)),((9,10,11,12),(13,10,15,12)),((9,11,11,13),(13,11,15,13)),((9,10,10,13),(14,10,15,13)),((9,11,11,11),(13,11,15,11)),((9,10,11,12),(13,10,15,12))]
    for r in forms[eyes-1]:
        d.line((r[0],r[1]-1,r[2],r[1]-1),fill=(46,33,31,255)); d.rectangle(r,fill=(24,28,37,255))
        d.point((r[0]+1,r[1]),fill=(241,242,229,255)); d.point((r[0]+1,r[1]+1),fill=(93,149,181,255))
    d.point((12,13),fill=(115,79,66,255)) if nose==1 else d.line((11,12,12,13),fill=(115,79,66,255))
    if nose==2: d.point((13,13),fill=(149,104,88,255))
    if mouth==1: d.line((11,14,13,14),fill=(111,45,55,255))
    elif mouth==2: d.line((10,14,14,14),fill=(111,45,55,255)); d.point((12,15),fill=(192,92,98,255))
    else: d.point((11,14),fill=(111,45,55,255)); d.point((13,14),fill=(111,45,55,255))
    return im

def hair_atlas():
    im=Image.new("RGBA",(64,64),(0,0,0,0)); d=ImageDraw.Draw(im)
    for y in range(16):
        for x in range(32):
            q=(x*3+y*5)%17; c=224 if q<3 else 180 if 7<=q<=10 else 239
            if y in (0,15) or x in (0,31): c=142
            d.point((x,y),fill=(c,c,c,255))
    for x in (3,8,14,21,27): d.line((x,1,max(1,x-2),13),fill=(255,255,255,255))
    for args in [(32,0,2,4,3,(224,224,224)),(40,0,1,7,1,(210,210,210)),(48,0,8,1,8,(236,236,236)),(0,24,2,8,2,(208,208,208)),(16,24,2,2,9,(176,176,176))]: uv(im,*args)
    return im

def main():
    for folder in DIRS.values():
        folder.mkdir(parents=True,exist_ok=True)
        for path in folder.glob("*.png"): path.unlink()
    for name,race in FALLBACKS.items(): actor_texture(name,race,"z").save(DIRS["base"]/f"{name}.png",optimize=True)
    for actor,race in ACTORS.items():
        for era in ERAS: actor_texture(actor,race,era).save(DIRS["actors"]/f"{actor}_{era}.png",optimize=True)
    for race in RACES:
        for era in ERAS:
            skin_texture(race,era).save(DIRS["races"]/f"{race}_{era}.png",optimize=True)
            portrait(race,era).save(DIRS["portraits"]/f"{race}_{era}.png",optimize=True)
    for n in range(1,3):
        for m in range(1,4):
            for e in range(1,7): face_decal(n,m,e).save(DIRS["faces"]/f"nose_{n}_mouth_{m}_eyes_{e}.png",optimize=True)
    hair_atlas().save(DIRS["hair"]/"hair_base.png",optimize=True)
    expected={"base":(18,(128,128)),"actors":(60,(128,128)),"races":(96,(64,64)),"portraits":(96,(64,64)),"faces":(36,(64,64)),"hair":(1,(64,64))}
    for name,(count,size) in expected.items():
        files=list(DIRS[name].glob("*.png"))
        if len(files)!=count: raise SystemExit(f"{name}: expected {count}, got {len(files)}")
        for p in files:
            with Image.open(p) as im:
                if im.mode!="RGBA" or im.size!=size or im.getchannel("A").getbbox() is None: raise SystemExit(f"Invalid asset: {p}")
                colors=im.getcolors(100000)
                if colors is None or not 5<=len(colors)<=256: raise SystemExit(f"Invalid palette: {p}")
    for p in DIRS["races"].glob("*.png"):
        with Image.open(p) as im:
            if im.getchannel("A").getextrema()!=(0,255): raise SystemExit(f"UV transparency lost: {p}")
    print("Validated 307 original low-resolution pixel-art textures.")

if __name__=="__main__": main()
