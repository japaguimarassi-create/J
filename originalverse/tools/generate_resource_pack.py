import argparse, json, random, shutil, zipfile
from pathlib import Path
from PIL import Image, ImageDraw
from asset_catalog import BLOCK_TEXTURES, ITEM_TEXTURES, PLAYER_ORIGINS, PLAYER_HYBRIDS, NPC_ARCHETYPES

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
def block_tex(name,path):
    r=random.Random(sum(map(ord,name))); s=sum(map(ord,name))
    base=(70+s%35,67+s*3%38,65+s*7%40)
    if any(k in name for k in ("glass","prism","crystal")): base=(55,117,139)
    elif any(k in name for k in ("spirit","verdant","fungal")): base=(58,102,68)
    elif "ore" in name: base=(67,66,70)
    elif "bone" in name: base=(147,133,112)
    im=Image.new("RGBA",(32,32),sh(base,-16)+(255,)); d=ImageDraw.Draw(im); d.rectangle((1,1,30,30),fill=base+(255,))
    for _ in range(105):
        x,y=r.randrange(2,30),r.randrange(2,30); z=r.choice((1,1,2,3))
        d.rectangle((x,y,min(30,x+z),min(30,y+z)),fill=sh(base,r.choice((-30,-18,14,25,39)))+(255,))
    if "ore" in name:
        for x,y in ((7,7),(21,11),(13,23),(25,25)):
            d.polygon(((x,y-3),(x+3,y-1),(x+2,y+3),(x-2,y+2)),fill=(224,135,77,255)); d.point((x,y-2),fill=(255,220,155,255))
    elif "brick" in name or "tiles" in name:
        for y in (10,21): d.line((1,y,30,y),fill=sh(base,-42)+(255,))
        d.line((15,1,15,10),fill=sh(base,-42)+(255,)); d.line((8,11,8,21),fill=sh(base,-42)+(255,)); d.line((22,22,22,30),fill=sh(base,-42)+(255,))
    elif any(k in name for k in ("glass","prism","crystal")):
        d.line((5,26,14,4,24,25),fill=(177,245,255,255),width=2); d.line((7,27,23,7),fill=(111,190,218,255),width=1)
    elif "bone" in name: d.line((6,7,25,26),fill=(204,189,164,255),width=3); d.line((25,6,7,25),fill=(109,96,85,255),width=1)
    else: d.line((3,27,14,17,27,4),fill=sh(base,42)+(255,),width=1)
    save(im,path)
def item_tex(name,path):
    s=sum(map(ord,name)); c=(100+s%140,85+s*3%160,90+s*7%150)
    im=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(im)
    d.polygon(((16,2),(27,12),(24,25),(16,30),(6,23),(4,11)),fill=(20,24,34,255))
    d.polygon(((16,4),(25,12),(22,23),(16,27),(8,21),(7,12)),fill=c+(255,))
    d.polygon(((16,6),(21,12),(16,22),(11,13)),fill=sh(c,48)+(255,))
    d.line((8,22,16,27,22,23),fill=(245,236,206,255),width=1)
    if any(k in name for k in ("seal","sigil","token")):
        d.ellipse((11,10,21,20),outline=(255,239,178,255),width=2); d.line((16,8,16,23),fill=(255,247,204,255),width=1)
    elif any(k in name for k in ("spore","pearl")):
        d.ellipse((11,10,21,20),fill=(220,249,211,255)); d.point((13,12),fill=(255,255,255,255))
    else: d.line((11,16,21,16),fill=(255,249,218,255),width=2); d.line((16,11,16,21),fill=(255,249,218,255),width=2)
    save(im,path)
def skin_tex(name,palette,index,path):
    skin,hair,cloth,dark,accent=palette
    ss,hh,cl,ch,al=sh(skin,-38),sh(hair,36),sh(cloth,25),sh(cloth,-24),sh(accent,35)
    im=Image.new("RGBA",(64,64),(0,0,0,0)); d=ImageDraw.Draw(im)
    def R(box,c): d.rectangle(box,fill=c+(255,))
    R((8,8,15,15),skin); R((0,8,7,15),ss); R((16,8,23,15),ss); R((24,8,31,15),sh(skin,-12))
    R((8,0,15,7),hair); R((16,0,23,7),hh); R((9,11,10,11),dark); R((13,11,14,11),dark)
    R((11,12,12,13),ss); R((10,14,13,14),accent if index==3 else ss); R((8,8,15,9),hair)
    if index==0: R((9,7,10,9),hh); R((13,6,14,9),hh)
    elif index==1: R((8,8,9,15),hair); R((14,8,15,15),hair)
    elif index==2: R((8,7,15,9),hh); R((10,6,11,9),hair)
    else: R((8,8,15,10),dark); R((9,9,14,10),accent)
    R((20,20,27,31),cloth); R((32,20,39,31),ch); R((16,20,19,31),ch); R((28,20,31,31),cl)
    R((20,16,27,19),cl); R((28,16,35,19),ch); R((22,20,25,21),skin); R((20,22,27,23),accent)
    R((23,24,24,30),dark); R((21,25,22,28),cl); R((25,25,26,28),al); R((20,30,27,31),dark)
    R((44,20,47,31),cloth); R((40,20,43,31),ch); R((44,16,47,19),cl); R((36,52,39,63),cloth)
    R((32,52,35,63),ch); R((36,48,39,51),cl); R((44,29,47,31),skin); R((36,61,39,63),skin)
    R((44,23,47,24),accent); R((36,56,39,57),accent); R((4,20,7,31),dark); R((0,20,3,31),ch)
    R((4,16,7,19),cl); R((20,52,23,63),dark); R((16,52,19,63),ch); R((20,48,23,51),cl)
    R((0,29,7,31),accent if index in (1,3) else dark); R((16,61,23,63),accent if index in (1,3) else dark)
    R((40,8,47,15),hair); R((48,8,55,15),hh); R((40,0,47,7),hh)
    R((20,36,27,47),cl); R((32,36,39,47),ch); R((16,36,19,47),ch); R((28,36,31,47),accent)
    R((20,32,27,35),accent); R((44,36,47,47),cl); R((40,36,43,47),ch)
    R((52,52,55,63),cl); R((48,52,51,63),ch); R((4,36,7,47),dark); R((0,36,3,47),ch)
    R((20,36,23,47),dark); R((16,36,19,47),ch); R((23,37,24,45),accent); R((44,39,47,40),al)
    if "cinerian" in name or "ash" in name:
        for x in (9,12,14): R((x,12,x,14),accent)
    if "glass" in name or "prism" in name: R((9,10,10,12),al); R((13,10,14,12),al); R((22,26,22,28),al)
    if "mycelian" in name or "verdant" in name: R((8,10,8,13),accent); R((15,10,15,13),accent); R((29,37,30,39),al)
    if "hybrid" in name or index==3: R((10,10,10,14),accent); R((13,12,14,13),al); R((23,26,24,28),al)
    if "azure_veil_mentor" in name:
        R((8,11,15,12),dark); R((8,10,15,10),accent); R((22,25,25,26),accent)
    if "crimson_curse_regent" in name:
        R((9,10,10,14),accent); R((13,10,14,14),accent); R((21,25,22,29),accent); R((25,25,26,29),accent)
    if "storm_oracle" in name:
        R((8,10,15,11),accent); R((22,24,25,27),al)
    if "void_crowned" in name:
        R((8,8,15,9),dark); R((9,10,14,12),accent); R((23,25,24,29),accent)
    if index==0: R((8,11,15,12),dark); R((8,10,15,10),accent)
    elif index==1: R((20,24,21,27),al); R((26,24,27,27),al)
    elif index==2: R((8,13,15,14),sh(skin,-52)); R((20,27,27,28),accent)
    else: R((8,10,15,11),accent); R((20,24,27,25),al); R((44,22,47,23),al)
    save(im,path)
def generate_resource_pack(pack_dir,mod_dir,archive):
    pack_dir,mod_dir,archive=Path(pack_dir),Path(mod_dir),Path(archive)
    for p in (pack_dir,mod_dir):
        if p.exists(): shutil.rmtree(p)
        p.mkdir(parents=True,exist_ok=True)
    (pack_dir/"pack.mcmeta").write_text(json.dumps({"pack":{"pack_format":15,"description":"OriginalVerse Beta 0.0.1 — expanded original textures and skins"}},ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
    (pack_dir/"README.txt").write_text("OriginalVerse Resource Pack — Minecraft Java 1.20.1\n48 block textures, 24 item icons and 224 character skins.\nPlayer skins are manual cosmetics in this beta. NPC skins are registered resources for future entity renderers.\nIncludes original azure blindfolded mentor and crimson curse-regent visual families.\n",encoding="utf-8")
    def putjson(path,data):
        path.parent.mkdir(parents=True,exist_ok=True); path.write_text(json.dumps(data,indent=2)+"\n",encoding="utf-8")
    catalog_root=Path(__file__).resolve().parents[1]/"data"/"catalogs"
    runtime_catalogs=mod_dir/"data/originalverse/catalogs"
    runtime_catalogs.mkdir(parents=True,exist_ok=True)
    for filename in ("species.json","classes.json","professions.json","hybrid_compatibility.json"):
        shutil.copy2(catalog_root/filename,runtime_catalogs/filename)
    putjson(runtime_catalogs/"skin_variants.json",{"species":PLAYER_ORIGINS,"hybrids":PLAYER_HYBRIDS})
    for block in BLOCK_TEXTURES:
        tex=pack_dir/"assets/originalverse/textures/block"/(block+".png"); block_tex(block,tex)
        dest=mod_dir/"assets/originalverse/textures/block"/(block+".png"); dest.parent.mkdir(parents=True,exist_ok=True); shutil.copy2(tex,dest)
        putjson(mod_dir/"assets/originalverse/models/block"/(block+".json"),{"parent":"minecraft:block/cube_all","textures":{"all":"originalverse:block/"+block}})
        putjson(mod_dir/"assets/originalverse/blockstates"/(block+".json"),{"variants":{"":{"model":"originalverse:block/"+block}}})
        putjson(mod_dir/"assets/originalverse/models/item"/(block+".json"),{"parent":"originalverse:block/"+block})
        putjson(mod_dir/"data/originalverse/loot_tables/blocks"/(block+".json"),{"type":"minecraft:block","pools":[{"rolls":1,"entries":[{"type":"minecraft:item","name":"originalverse:"+block}],"conditions":[{"condition":"minecraft:survives_explosion"}]}]})
    for item in ITEM_TEXTURES:
        tex=pack_dir/"assets/originalverse/textures/item"/(item+".png"); item_tex(item,tex)
        dest=mod_dir/"assets/originalverse/textures/item"/(item+".png"); dest.parent.mkdir(parents=True,exist_ok=True); shutil.copy2(tex,dest)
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
    lang={"itemGroup.originalverse.main":"OriginalVerse"}
    lang.update({
        "key.categories.originalverse":"OriginalVerse",
        "key.originalverse.open_character":"Open character selection",
        "key.originalverse.toggle_hud":"Toggle OriginalVerse HUD",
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
    putjson(mod_dir/"pack.mcmeta",{"pack":{"pack_format":15,"description":"OriginalVerse embedded textures"}})
    archive.parent.mkdir(parents=True,exist_ok=True)
    if archive.exists(): archive.unlink()
    with zipfile.ZipFile(archive,"w",zipfile.ZIP_DEFLATED,compresslevel=9) as z:
        for p in sorted(pack_dir.rglob("*")):
            if p.is_file(): z.write(p,p.relative_to(pack_dir).as_posix())
    total=len(BLOCK_TEXTURES)+len(ITEM_TEXTURES)+sum(map(len,PLAYER_ORIGINS.values()))+sum(map(len,PLAYER_HYBRIDS.values()))+sum(map(len,NPC_ARCHETYPES.values()))
    print("Generated %d textures: %d blocks, %d items, 144 player skins, 80 NPC skins"%(total,len(BLOCK_TEXTURES),len(ITEM_TEXTURES)))
def main():
    p=argparse.ArgumentParser(); p.add_argument("--pack-dir",required=True); p.add_argument("--mod-resources",required=True); p.add_argument("--archive",required=True)
    a=p.parse_args(); generate_resource_pack(a.pack_dir,a.mod_resources,a.archive)
if __name__=="__main__": main()
