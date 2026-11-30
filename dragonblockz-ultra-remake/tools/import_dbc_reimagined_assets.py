import argparse
import json
import zipfile
from pathlib import Path
from PIL import Image, ImageDraw, PngImagePlugin

ACTORS = {
    "android_sentinel": "assets/jinryuudragonbc/npcs/c16.png",
    "arcosian_guard": "assets/jinryuudragonbc/npcs/hell02.png",
    "bio_android_stalker": "assets/jinryuudragonbc/npcs/Saibaiman.png",
    "cerealian_sniper": "assets/jinryuudragonbc/npcs/redribbon_soldier.png",
    "demon_raider": "assets/jinryuudragonbc/npcs/hell01.png",
    "galactic_soldier": "assets/jinryuudragonbc/npcs/soldier1.png",
    "hera_bounty_hunter": "assets/jinryuudragonbc/npcs/shu.png",
    "kai_scholar": "assets/jinryuudragonbc/npcs/whis.png",
    "majin_outcast": "assets/jinryuudragonbc/cc/majin/majin.png",
    "namekian_elder": "assets/jinryuudragonbc/npcs/piccolo1.png",
    "saiyan_raider": "assets/jinryuudragonbc/npcs/raditz.png",
    "yardratian_mentor": "assets/jinryuudragonbc/npcs/roshi.png",
    "kai_guardian_ally": "assets/jinryuudragonbc/npcs/whis.png",
    "namekian_scout_ally": "assets/jinryuudragonbc/npcs/namek03.png",
    "saiyan_vanguard_ally": "assets/jinryuudragonbc/npcs/saiyan01.png",
}

RACES = {
    "adaptive_alien": "assets/jinryuudragonbc/npcs/Saibaiman.png",
    "ancient_oni": "assets/jinryuudragonbc/npcs/hell01.png",
    "angel": "assets/jinryuudragonbc/npcs/whis.png",
    "arcosian": "assets/jinryuudragonbc/npcs/hell02.png",
    "bio_android": "assets/jinryuudragonbc/npcs/Saibaiman.png",
    "cerealian": "assets/jinryuudragonbc/npcs/mai.png",
    "demon": "assets/jinryuudragonbc/npcs/hell01.png",
    "dragonkin": "assets/jinryuudragonbc/npcs/namek04.png",
    "elite_saiyan": "assets/jinryuudragonbc/npcs/vegeta.png",
    "frost_demon": "assets/jinryuudragonbc/npcs/hell02.png",
    "glind": "assets/jinryuudragonbc/npcs/whis.png",
    "half_saiyan": "assets/jinryuudragonbc/npcs/gohan1.png",
    "hera": "assets/jinryuudragonbc/npcs/shu.png",
    "human": "assets/jinryuudragonbc/npcs/yamcha1.png",
    "kai": "assets/jinryuudragonbc/npcs/whis.png",
    "low_class_saiyan": "assets/jinryuudragonbc/npcs/raditz.png",
    "majin": "assets/jinryuudragonbc/cc/majin/majin.png",
    "martial_human": "assets/jinryuudragonbc/npcs/yamcha2.png",
    "namekian_clan": "assets/jinryuudragonbc/npcs/namek01.png",
    "namekian_warrior": "assets/jinryuudragonbc/npcs/piccolo1.png",
    "saiyan": "assets/jinryuudragonbc/npcs/saiyan02.png",
    "spiritual_human": "assets/jinryuudragonbc/npcs/roshi.png",
    "tuffle": "assets/jinryuudragonbc/npcs/general_blue.png",
    "yardratian": "assets/jinryuudragonbc/npcs/yamcha3.png",
}

STYLES = {
    "android_sentinel": ((52,83,118),(187,155,62),(193,205,218),(36,49,64)),
    "arcosian_guard": ((81,89,139),(145,63,180),(220,230,244),(39,42,69)),
    "bio_android_stalker": ((43,111,66),(183,204,74),(196,179,78),(24,55,43)),
    "cerealian_sniper": ((47,62,88),(186,58,70),(187,203,218),(34,37,51)),
    "demon_raider": ((89,33,48),(204,68,62),(225,159,76),(39,18,31)),
    "galactic_soldier": ((39,54,83),(201,54,67),(189,203,219),(24,31,47)),
    "hera_bounty_hunter": ((68,61,103),(200,151,68),(188,196,214),(30,29,51)),
    "kai_scholar": ((51,74,139),(205,179,97),(225,229,238),(28,35,74)),
    "majin_outcast": ((108,44,83),(222,183,96),(219,163,185),(51,22,54)),
    "namekian_elder": ((41,90,61),(198,171,78),(193,219,182),(24,54,45)),
    "saiyan_raider": ((31,42,64),(198,65,51),(208,183,128),(22,23,31)),
    "yardratian_mentor": ((52,69,91),(195,91,116),(194,207,195),(31,39,51)),
    "kai_guardian_ally": ((52,73,131),(217,184,91),(230,235,245),(31,39,79)),
    "namekian_scout_ally": ((43,93,65),(202,182,85),(203,221,185),(25,56,46)),
    "saiyan_vanguard_ally": ((36,58,87),(83,183,207),(199,210,222),(25,28,39)),
}

ERAS = {
    "classic": (1.000,0.995,0.990),
    "z": (1.000,1.000,1.000),
    "gt": (1.010,0.998,1.008),
    "super": (0.995,1.006,1.012),
}

RACE_TINTS = {
    "bio_android": (0.985,1.015,0.985),
    "ancient_oni": (1.020,0.985,0.985),
    "arcosian": (0.985,1.000,1.025),
    "frost_demon": (0.995,0.985,1.025),
    "kai": (1.015,0.995,1.020),
    "glind": (0.985,1.000,1.025),
}

SOURCE_PAGE = "https://modrinth.com/resourcepack/dbc-reimagined/version/V4"

def shade(color, factor):
    return tuple(max(0,min(255,round(v*factor))) for v in color)

def grade(image, factors):
    result = image.convert("RGBA").copy()
    pixels = result.load()
    for y in range(result.height):
        for x in range(result.width):
            r,g,b,a = pixels[x,y]
            if a:
                pixels[x,y] = (min(255,round(r*factors[0])),min(255,round(g*factors[1])),min(255,round(b*factors[2])),a)
    return result

def legacy_skin(image):
    image = image.convert("RGBA")
    w,h = image.size
    if (w,h) == (128,64):
        return image.copy()
    if (w,h) == (64,32):
        return image.resize((128,64),Image.Resampling.NEAREST)
    if (w,h) == (64,64):
        return image.crop((0,0,64,32)).resize((128,64),Image.Resampling.NEAREST)
    if w >= 128 and h >= 64 and w == h * 2:
        return image.resize((128,64),Image.Resampling.NEAREST)
    if w >= 64 and h >= 32 and w == h * 2:
        return image.resize((128,64),Image.Resampling.NEAREST)
    raise ValueError(f"Unsupported or non-biped DBC UV dimensions: {w}x{h}")

def modern_skin(image):
    legacy = legacy_skin(image).resize((64,32),Image.Resampling.NEAREST)
    skin = Image.new("RGBA",(64,64),(0,0,0,0))
    skin.paste(legacy,(0,0))
    if image.size == (64,64):
        left_arm = image.crop((32,48,48,64)).convert("RGBA")
        left_leg = image.crop((16,48,32,64)).convert("RGBA")
        if left_arm.getchannel("A").getbbox():
            skin.paste(left_arm,(32,48))
        else:
            skin.paste(legacy.crop((40,16,56,32)).transpose(Image.Transpose.FLIP_LEFT_RIGHT),(32,48))
        if left_leg.getchannel("A").getbbox():
            skin.paste(left_leg,(16,48))
        else:
            skin.paste(legacy.crop((0,16,16,32)).transpose(Image.Transpose.FLIP_LEFT_RIGHT),(16,48))
    else:
        skin.paste(legacy.crop((40,16,56,32)).transpose(Image.Transpose.FLIP_LEFT_RIGHT),(32,48))
        skin.paste(legacy.crop((0,16,16,32)).transpose(Image.Transpose.FLIP_LEFT_RIGHT),(16,48))
    return skin

def panel(draw, rect, base, accent, metal, kind="panel"):
    x,y,w,h = rect
    x2,y2 = x+w-1,y+h-1
    draw.rectangle((x,y,x2,y2),fill=(*base,255))
    if h>1:
        draw.line((x,y,x2,y),fill=(*shade(base,1.28),255))
        draw.line((x,y2,x2,y2),fill=(*shade(base,.52),255))
    if w>1:
        draw.line((x,y,x,y2),fill=(*shade(base,.65),255))
        draw.line((x2,y,x2,y2),fill=(*shade(base,1.18),255))
    if kind=="energy":
        draw.rectangle((x+1,y+1,x2-1,y2-1),fill=(*accent,255))
        if w>4 and h>3:
            draw.point((x+w//2,y+h//2),fill=(255,255,232,255))
    elif kind=="strap" and h>2:
        cy=y+h//2
        draw.line((x+1,cy,x2-1,cy),fill=(*accent,255))
        draw.rectangle((x+w//2-1,y+1,x+w//2+1,y2-1),fill=(*metal,255))
    else:
        if w>7 and h>4:
            mid=x+w//2
            draw.line((mid,y+2,mid,y2-2),fill=(*shade(base,.72),255))
        if w>12 and h>5:
            draw.point((x+2,y+2),fill=(*accent,255))
            draw.point((x2-2,y2-2),fill=(*metal,255))

def add_extras(atlas, actor_id):
    base,accent,metal,dark = STYLES[actor_id]
    draw=ImageDraw.Draw(atlas)
    panel(draw,(0,64,4,7),accent,metal,base,"energy")
    panel(draw,(5,64,4,7),accent,metal,base,"energy")
    panel(draw,(10,64,10,6),base,accent,metal)
    panel(draw,(21,64,10,6),base,accent,metal)
    panel(draw,(32,64,7,4),dark,accent,metal)
    panel(draw,(40,64,8,6),accent,metal,base,"energy")
    panel(draw,(49,64,8,9),base,accent,metal,"energy")
    panel(draw,(58,64,10,4),base,accent,metal,"energy")
    panel(draw,(69,64,32,9),metal,accent,base,"energy")
    panel(draw,(0,76,20,9),base,accent,metal)
    panel(draw,(22,76,26,7),dark,accent,metal,"strap")
    panel(draw,(50,76,16,9),base,accent,metal)
    panel(draw,(68,76,18,9),base,accent,metal)
    panel(draw,(87,76,18,9),base,accent,metal)
    panel(draw,(0,90,24,15),metal,accent,base)
    panel(draw,(25,90,24,15),metal,accent,base)
    panel(draw,(50,90,24,12),base,accent,metal)
    panel(draw,(75,90,18,9),dark,accent,metal)
    panel(draw,(94,90,18,9),dark,accent,metal)
    panel(draw,(75,100,19,7),base,accent,metal)
    panel(draw,(95,100,18,9),accent,metal,base)
    panel(draw,(116,100,8,4),dark,accent,metal,"energy")

def face_texture(nose,mouth,eyes):
    image=Image.new("RGBA",(64,64),(0,0,0,0))
    d=ImageDraw.Draw(image)
    a,b={
        1:((0,2,2,3),(5,2,7,3)),
        2:((0,1,2,4),(5,1,7,4)),
        3:((0,2,3,3),(4,2,7,3)),
        4:((1,1,2,4),(5,1,6,4)),
        5:((0,2,2,2),(5,2,7,2)),
        6:((0,1,3,2),(4,1,7,2))
    }[eyes]
    brow=(53,38,35,255); eye=(31,34,43,255); white=(239,239,225,255); iris=(92,145,171,255)
    d.line((a[0],a[1],a[2],a[1]),fill=brow); d.line((b[0],b[1],b[2],b[1]),fill=brow)
    d.rectangle(a,fill=eye); d.rectangle(b,fill=eye)
    if eyes in (1,2,4,6):
        for x,y in ((a[0]+1,a[1]+1),(b[0]+1,b[1]+1)):
            d.point((x,y),fill=white); d.point((x,min(7,y+1)),fill=iris)
    else:
        d.point((a[0]+1,a[1]),fill=white); d.point((b[0]+1,b[1]),fill=white)
    if nose==1:
        d.point((4,4),fill=(110,73,61,255)); d.point((3,4),fill=(150,104,85,255))
    else:
        d.line((3,3,4,4),fill=(110,73,61,255)); d.point((5,4),fill=(150,104,85,255))
    if mouth==1:
        d.line((3,6,5,6),fill=(112,50,57,255))
    elif mouth==2:
        d.line((2,6,6,6),fill=(112,50,57,255)); d.point((4,7),fill=(190,94,101,255))
    else:
        d.point((3,6),fill=(112,50,57,255)); d.line((4,7,5,6),fill=(112,50,57,255))
    result=Image.new("RGBA",(64,64),(0,0,0,0))
    result.alpha_composite(image,(8,8))
    return result

def hair_texture():
    image=Image.new("RGBA",(64,64),(0,0,0,0))
    d=ImageDraw.Draw(image)
    for y in range(16):
        for x in range(32):
            base=220-y*3
            strand=(x*3+y*5)%13
            value=max(92,min(255,base+(16 if strand in (0,1,2) else -17 if strand in (7,8,9) else 0)))
            d.point((x,y),fill=(value,value,value,255))
    for x in (3,8,14,21,27):
        d.line((x,1,max(0,x-2),13),fill=(248,248,248,255))
    d.line((0,15,31,15),fill=(92,92,92,255))
    return image

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--archive",required=True)
    parser.add_argument("--resources",default="src/main/resources/assets/dbzur/textures")
    parser.add_argument("--report",default="build/dbc-texture-import-report.json")
    args=parser.parse_args()
    archive=Path(args.archive)
    root=Path(args.resources)
    if not archive.is_file() or not zipfile.is_zipfile(archive):
        raise SystemExit("A valid DBC Reimagined V4 ZIP is required; no generated-texture fallback is permitted")
    report={"source":SOURCE_PAGE,"license":"BSD-2-Clause as declared by Modrinth project metadata; archive has no standalone license file","actors":{},"races":{},"dimensions":{}}
    with zipfile.ZipFile(archive) as z:
        corrupt=z.testzip()
        if corrupt: raise SystemExit(f"Corrupt source member: {corrupt}")
        names=set(z.namelist())
        missing=sorted((set(ACTORS.values())|set(RACES.values()))-names)
        if missing: raise SystemExit("Missing source textures: "+", ".join(missing))
        for actor,path in ACTORS.items():
            source=Image.open(z.open(path)).convert("RGBA")
            base=legacy_skin(source)
            for era,factors in ERAS.items():
                atlas=Image.new("RGBA",(128,128),(0,0,0,0))
                atlas.alpha_composite(grade(base,factors),(0,0))
                add_extras(atlas,actor)
                info=PngImagePlugin.PngInfo()
                info.add_text("Source","DBC Reimagined V4")
                info.add_text("SourceFile",path)
                info.add_text("SourcePage",SOURCE_PAGE)
                info.add_text("License","BSD-2-Clause as declared by Modrinth project metadata")
                target=root/"entity"/"actors"/f"{actor}_{era}.png"
                target.parent.mkdir(parents=True,exist_ok=True)
                atlas.save(target,optimize=True,pnginfo=info)
                report["actors"][f"{actor}_{era}"]={"source":path,"size":[128,128]}
        for race,path in RACES.items():
            source=Image.open(z.open(path)).convert("RGBA")
            skin=modern_skin(source)
            race_tint=RACE_TINTS.get(race,(1.0,1.0,1.0))
            for era,factors in ERAS.items():
                combined=tuple(factors[index]*race_tint[index] for index in range(3))
                output=grade(skin,combined)
                info=PngImagePlugin.PngInfo()
                info.add_text("Source","DBC Reimagined V4")
                info.add_text("SourceFile",path)
                info.add_text("SourcePage",SOURCE_PAGE)
                info.add_text("Conversion","Legacy DBC UV normalized to 64x64 player skin; source left limbs retained when present")
                info.add_text("License","BSD-2-Clause as declared by Modrinth project metadata")
                target=root/"entity"/"races"/f"{race}_{era}.png"
                target.parent.mkdir(parents=True,exist_ok=True)
                output.save(target,optimize=True,pnginfo=info)
                portrait=Image.new("RGBA",(64,64),(27,34,49,255))
                d=ImageDraw.Draw(portrait)
                d.rectangle((1,1,62,62),outline=(223,183,89,255),width=2)
                torso=output.crop((20,20,28,32)).resize((42,19),Image.Resampling.NEAREST)
                face=output.crop((8,8,16,16)).resize((28,28),Image.Resampling.NEAREST)
                hair=output.crop((40,8,48,16)).resize((28,12),Image.Resampling.NEAREST)
                portrait.alpha_composite(torso,(11,44))
                portrait.alpha_composite(face,(18,13))
                portrait.alpha_composite(hair,(18,8))
                portrait.save(root/"gui"/"races"/f"{race}_{era}.png",optimize=True,pnginfo=info)
                report["races"][f"{race}_{era}"]={"source":path,"size":[64,64]}
    face_dir=root/"entity"/"faces"
    for nose in range(1,3):
        for mouth in range(1,4):
            for eyes in range(1,7):
                face_texture(nose,mouth,eyes).save(face_dir/f"nose_{nose}_mouth_{mouth}_eyes_{eyes}.png",optimize=True)
    hair_texture().save(root/"entity"/"hair"/"hair_base.png",optimize=True)
    for folder,count,size in [
        ("entity/actors",60,(128,128)),
        ("entity/races",96,(64,64)),
        ("entity/faces",36,(64,64)),
        ("entity/hair",1,(64,64)),
        ("gui/races",96,(64,64))
    ]:
        files=sorted((root/folder).glob("*.png"))
        if len(files)!=count: raise SystemExit(f"{folder}: expected {count}, found {len(files)}")
        for path in files:
            with Image.open(path) as image:
                if image.mode!="RGBA" or image.size!=size or image.getchannel("A").getbbox() is None:
                    raise SystemExit(f"Invalid or blank visual asset: {path} {image.mode} {image.size}")
        report["dimensions"][folder]={"count":count,"size":list(size)}
    report_path=Path(args.report)
    report_path.parent.mkdir(parents=True,exist_ok=True)
    report_path.write_text(json.dumps(report,indent=2,ensure_ascii=False),encoding="utf-8")
    print(f"Imported {len(report['actors'])} NPC textures and {len(report['races'])} race skins from DBC Reimagined V4; validated 289 files.")

if __name__=="__main__":
    main()
