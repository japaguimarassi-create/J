import gzip, json, struct, sys, tempfile, unittest, zipfile
from pathlib import Path
from PIL import Image
TOOLS=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(TOOLS))
from asset_catalog import BLOCK_TEXTURES, ITEM_TEXTURES, PLAYER_ORIGINS, PLAYER_HYBRIDS, NPC_ARCHETYPES
from generate_resource_pack import generate_resource_pack
from build_hd_resource_pack import build as build_hd_pack
class ResourcePackContractTests(unittest.TestCase):
 def setUp(self):
  self.tmp=tempfile.TemporaryDirectory(); root=Path(self.tmp.name)
  self.pack=root/"pack"; self.mod=root/"mod"; self.archive=root/"pack.zip"
 def tearDown(self): self.tmp.cleanup()
 def test_every_family_has_four_variants(self):
  self.assertEqual((len(PLAYER_ORIGINS),len(PLAYER_HYBRIDS),len(NPC_ARCHETYPES)),(18,18,20))
  for group in (PLAYER_ORIGINS,PLAYER_HYBRIDS,NPC_ARCHETYPES):
   for key,variants in group.items():
    self.assertEqual(len(variants),4,key); self.assertEqual(len(set(variants)),4,key)
 def test_generates_320_textures_and_pack_format(self):
  generate_resource_pack(self.pack,self.mod,self.archive)
  self.assertEqual(len(list((self.pack/"assets/originalverse/textures").rglob("*.png"))),len(BLOCK_TEXTURES)+len(ITEM_TEXTURES)+248)
  metadata=json.loads((self.pack/"pack.mcmeta").read_text()); self.assertEqual(metadata["pack"]["pack_format"],15)
 def test_expected_dimensions(self):
  generate_resource_pack(self.pack,self.mod,self.archive)
  paths=[("block/ashstone.png",(32,32)),("item/cinerary_core.png",(32,32)),("entity/player/human_frontier.png",(64,64)),("entity/player/hybrid_human_cinerian_rare_mutation.png",(64,64)),("entity/npc/oni_exile_moon.png",(64,64))]
  for rel,size in paths:
   with Image.open(self.pack/"assets/originalverse/textures"/rel) as im: self.assertEqual(im.size,size,rel)
 def test_registered_blocks_receive_models_states_and_loot(self):
  generate_resource_pack(self.pack,self.mod,self.archive)
  for name in BLOCK_TEXTURES:
   self.assertTrue((self.mod/"assets/originalverse/models/block"/(name+".json")).is_file())
   self.assertTrue((self.mod/"assets/originalverse/blockstates"/(name+".json")).is_file())
   self.assertTrue((self.mod/"data/originalverse/loot_tables/blocks"/(name+".json")).is_file())
 def test_content_catalogs_have_valid_and_unique_entries(self):
  root=Path(__file__).resolve().parents[2]/"data"/"catalogs"
  expected={"species.json":18,"classes.json":32,"professions.json":24,"talents.json":24,"mutations.json":20,"awakenings.json":16,"creatures.json":24,"world_regions.json":18,"equipment_families.json":20,"combat_styles.json":18}
  catalogs={}
  for filename,count in expected.items():
   data=json.loads((root/filename).read_text(encoding="utf-8"))
   self.assertEqual(len(data),count,filename)
   ids=[entry["id"] for entry in data]
   self.assertEqual(len(ids),len(set(ids)),filename)
   catalogs[filename]=data
  species_ids={entry["id"] for entry in catalogs["species.json"]}
  hybrids=json.loads((root/"hybrid_compatibility.json").read_text(encoding="utf-8"))
  self.assertEqual(len(hybrids),18)
  for pair in hybrids:
   self.assertIn(pair["primary"],species_ids)
   self.assertIn(pair["secondary"],species_ids)
   self.assertEqual(len(pair["phenotypes"]),4)
 def test_runtime_catalogs_are_embedded_and_match_source(self):
  generate_resource_pack(self.pack,self.mod,self.archive)
  source=Path(__file__).resolve().parents[2]/"data"/"catalogs"
  runtime=self.mod/"data/originalverse/catalogs"
  for filename in ("species.json","classes.json","professions.json","hybrid_compatibility.json","creatures.json","npcs.json","structures.json"):
   self.assertEqual(json.loads((runtime/filename).read_text(encoding="utf-8")),
                    json.loads((source/filename).read_text(encoding="utf-8")))
  variants=json.loads((runtime/"skin_variants.json").read_text(encoding="utf-8"))
  self.assertEqual(variants["species"],PLAYER_ORIGINS)
  self.assertEqual(variants["hybrids"],PLAYER_HYBRIDS)
  java=Path(__file__).resolve().parents[2]/"src/main/java/com/originalverse"
  for filename in ("domain/CharacterCatalog.java","domain/CharacterProfile.java","PlayerProfileEvents.java"):
   self.assertTrue((java/filename).is_file(),filename)
 def test_artwork_has_material_detail_and_pack_icon(self):
  generate_resource_pack(self.pack,self.mod,self.archive)
  icon=Image.open(self.pack/"pack.png")
  self.assertEqual(icon.size,(128,128))
  block=Image.open(self.pack/"assets/originalverse/textures/block/ashstone.png").convert("RGBA")
  item=Image.open(self.pack/"assets/originalverse/textures/item/cinerary_core.png").convert("RGBA")
  skin=Image.open(self.pack/"assets/originalverse/textures/entity/player/human_frontier.png").convert("RGBA")
  self.assertGreater(len(block.getcolors(4096) or []),24,"block material texture must not be flat")
  self.assertGreater(len(item.getcolors(4096) or []),8,"item icon must contain highlight and shadow detail")
  self.assertGreater(len(skin.getcolors(4096) or []),10,"skin must contain layered garment and facial detail")
  wood=Image.open(self.pack/"assets/originalverse/textures/block/heartwood_planks.png").convert("RGB")
  pixels=list(wood.getdata())
  self.assertGreater(sum(r-g for r,g,b in pixels)/len(pixels),15,"heartwood planks must read as warm timber, not green stone")
  block_files=list((self.pack/"assets/originalverse/textures/block").glob("*.png"))
  self.assertEqual(len({p.read_bytes() for p in block_files}),len(BLOCK_TEXTURES),"each block needs its own visual identity")
  animated_blocks=("emberglass_block","prism_cluster","spirit_moss","fungal_growth","abyssal_vent","resonant_stone","rune_seal_block")
  for name in animated_blocks:
   texture=self.pack/"assets/originalverse/textures/block"/(name+".png")
   with Image.open(texture) as image: self.assertEqual(image.size,(32,128),name)
   meta=json.loads((self.pack/"assets/originalverse/textures/block"/(name+".png.mcmeta")).read_text())
   self.assertEqual(len(meta["animation"]["frames"]),4,name)
  for name in ("prism_core","spirit_essence_vial","void_fragment","awakening_ember"):
   texture=self.pack/"assets/originalverse/textures/item"/(name+".png")
   with Image.open(texture) as image: self.assertEqual(image.size,(32,128),name)
   self.assertTrue((self.pack/"assets/originalverse/textures/item"/(name+".png.mcmeta")).is_file(),name)
  self.assertTrue((self.mod/"assets/originalverse/textures/block/emberglass_block.png.mcmeta").is_file())
  self.assertTrue((self.mod/"assets/originalverse/textures/item/prism_core.png.mcmeta").is_file())


 def test_npc_and_creature_runtime_catalogs_and_textures(self):
  generate_resource_pack(self.pack,self.mod,self.archive)
  runtime=self.mod/"data/originalverse/catalogs"
  npcs=json.loads((runtime/"npcs.json").read_text(encoding="utf-8"))
  creatures=json.loads((runtime/"creatures.json").read_text(encoding="utf-8"))
  self.assertEqual(len(npcs),20)
  self.assertEqual(len(creatures),24)
  for item in npcs:
   texture=self.pack/"assets/originalverse/textures/entity/npc"/(item["id"]+"_"+item["skin_variant"]+".png")
   self.assertTrue(texture.is_file(),item["id"])
  for item in creatures:
   texture=self.pack/"assets/originalverse/textures/entity/creature"/(item["id"]+".png")
   self.assertTrue(texture.is_file(),item["id"])
  java=Path(__file__).resolve().parents[2]/"src/main/java/com/originalverse"
  for relative in ("entity/OriginalVerseNpc.java","entity/OriginalVerseCreature.java",
                   "npc/NpcService.java","client/screen/NpcDialogueScreen.java"):
   self.assertTrue((java/relative).is_file(),relative)

 def test_structure_blueprints_are_embedded_and_build_service_exists(self):
  generate_resource_pack(self.pack,self.mod,self.archive)
  source=Path(__file__).resolve().parents[2]
  source_catalog=json.loads((source/"data/catalogs/structures.json").read_text(encoding="utf-8"))
  runtime_catalog=json.loads((self.mod/"data/originalverse/catalogs/structures.json").read_text(encoding="utf-8"))
  self.assertEqual(source_catalog,runtime_catalog)
  self.assertEqual(len(source_catalog),4)
  self.assertEqual({item["id"] for item in source_catalog},
                   {"frontier_outpost","mycelial_nest","void_arena","lumen_shrine"})
  self.assertTrue((source/"src/main/java/com/originalverse/structure/StructureCatalog.java").is_file())
  self.assertTrue((source/"src/main/java/com/originalverse/structure/StructureService.java").is_file())
 def test_zip_has_hybrid_and_npc_variants(self):
  generate_resource_pack(self.pack,self.mod,self.archive)
  self.assertTrue(zipfile.is_zipfile(self.archive))
  with zipfile.ZipFile(self.archive) as z: names=set(z.namelist())
  self.assertIn("pack.mcmeta",names)
  self.assertIn("assets/originalverse/textures/entity/player/hybrid_human_cinerian_balanced.png",names)
  self.assertIn("assets/originalverse/textures/entity/player/hybrid_human_cinerian_rare_mutation.png",names)
  self.assertIn("assets/originalverse/textures/entity/npc/oni_exile_moon.png",names)

 def test_geckolib_models_animations_and_java_dependency(self):
  generate_resource_pack(self.pack,self.mod,self.archive)
  pack_assets=self.pack/"assets/originalverse"
  mod_assets=self.mod/"assets/originalverse"
  creature_models=sorted((pack_assets/"geo/entity/creature").glob("*.geo.json"))
  npc_models=sorted((pack_assets/"geo/entity/npc").glob("*.geo.json"))
  self.assertEqual(len(creature_models),24)
  self.assertEqual(len(npc_models),20)
  self.assertEqual(len(list((pack_assets/"geo/entity/creature/families").glob("*.geo.json"))),12)
  self.assertEqual(len(list((pack_assets/"geo/entity/npc/roles").glob("*.geo.json"))),6)
  for models in (creature_models,npc_models):
   identifiers=[json.loads(model.read_text(encoding="utf-8"))["minecraft:geometry"][0]["description"]["identifier"] for model in models]
   self.assertEqual(len(identifiers),len(set(identifiers)))
  for model in creature_models+npc_models:
   document=json.loads(model.read_text(encoding="utf-8"))
   self.assertEqual(document["format_version"],"1.12.0",model.name)
   geometry=document["minecraft:geometry"][0]
   self.assertEqual(geometry["description"]["texture_width"],64,model.name)
   self.assertEqual(geometry["description"]["texture_height"],64,model.name)
   bones=geometry["bones"]
   names={bone["name"] for bone in bones}
   self.assertTrue({"root","body","head","left_arm","right_arm","left_leg","right_leg"}.issubset(names),model.name)
   self.assertGreater(sum(len(bone.get("cubes",[])) for bone in bones),6,model.name)
   self.assertTrue((mod_assets/model.relative_to(pack_assets)).is_file(),model.name)
  for filename,prefix in (("creature.animation.json","creature"),("npc.animation.json","npc")):
   animation_file=pack_assets/"animations/entity"/filename
   document=json.loads(animation_file.read_text(encoding="utf-8"))
   animations=document["animations"]
   expected={f"animation.originalverse.{prefix}.{name}" for name in
             ("idle","walk","attack","hurt","special","wave")}
   self.assertTrue(expected.issubset(animations),filename)
   if prefix=="creature":
    special_bones=animations["animation.originalverse.creature.special"]["bones"]
    self.assertTrue({"body","head","left_arm","right_arm"}.issubset(special_bones))
   self.assertTrue((mod_assets/animation_file.relative_to(pack_assets)).is_file(),filename)
  java=Path(__file__).resolve().parents[2]
  build=(java/"build.gradle").read_text(encoding="utf-8")
  properties=(java/"gradle.properties").read_text(encoding="utf-8")
  toml=(java/"src/main/resources/META-INF/mods.toml").read_text(encoding="utf-8")
  creature=(java/"src/main/java/com/originalverse/entity/OriginalVerseCreature.java").read_text(encoding="utf-8")
  npc=(java/"src/main/java/com/originalverse/entity/OriginalVerseNpc.java").read_text(encoding="utf-8")
  for source in (creature,npc):
   self.assertIn("implements GeoEntity",source)
   self.assertIn("AnimatableInstanceCache",source)
   self.assertIn("registerControllers",source)
  self.assertIn("geckolib-forge-${minecraft_version}",build)
  self.assertIn("geckolib_version=4.8.6",properties)
  self.assertIn('modId="geckolib"',toml)


 def test_hd_pack_scales_textures_and_matching_geo_uvs(self):
  generate_resource_pack(self.pack,self.mod,self.archive)
  hd_archive=Path(self.tmp.name)/"hd-pack.zip"
  converted=build_hd_pack(self.archive,hd_archive)
  self.assertGreater(converted,0)
  with zipfile.ZipFile(hd_archive) as archive:
   names=set(archive.namelist())
   self.assertIn("assets/originalverse/geo/entity/creature/cinder_mite.geo.json",names)
   self.assertIn("assets/originalverse/geo/entity/npc/cinder_smith.geo.json",names)
   creature=Image.open(__import__("io").BytesIO(archive.read("assets/originalverse/textures/entity/creature/cinder_mite.png")))
   block=Image.open(__import__("io").BytesIO(archive.read("assets/originalverse/textures/block/ashstone.png")))
   self.assertEqual(creature.size,(512,512))
   self.assertEqual(block.size,(128,128))
   model=json.loads(archive.read("assets/originalverse/geo/entity/creature/cinder_mite.geo.json"))
   description=model["minecraft:geometry"][0]["description"]
   self.assertEqual((description["texture_width"],description["texture_height"]),(512,512))
   uv=model["minecraft:geometry"][0]["bones"][1]["cubes"][0]["uv"]
   self.assertIsInstance(uv,dict)
   self.assertEqual(set(uv),{"north","south","east","west","up","down"})
   self.assertEqual(uv["north"]["uv"],[160,160])
   self.assertEqual(uv["north"]["uv_size"],[64,96])
   self.assertEqual(uv["up"]["uv_size"],[64,32])
   for face in uv.values():
    self.assertEqual(len(face["uv"]),2)
    self.assertEqual(len(face["uv_size"]),2)
   self.assertTrue(archive.read("assets/originalverse/animations/entity/creature.animation.json"))


 def test_natural_worldgen_structures_and_creature_spawn_rules(self):
  generate_resource_pack(self.pack,self.mod,self.archive)
  root=self.mod/"data/originalverse"
  modifier=json.loads((root/"forge/biome_modifier/overworld_creatures.json").read_text(encoding="utf-8"))
  self.assertEqual(modifier["type"],"forge:add_spawns")
  self.assertEqual(modifier["biomes"],"#minecraft:is_overworld")
  self.assertEqual(modifier["spawners"]["type"],"originalverse:creature")
  expected={"frontier_outpost","mycelial_nest","void_arena","lumen_shrine"}
  for identifier in expected:
   structure=json.loads((root/"worldgen/structure"/(identifier+".json")).read_text(encoding="utf-8"))
   pool=json.loads((root/"worldgen/template_pool"/identifier/"start.json").read_text(encoding="utf-8"))
   structure_set=json.loads((root/"worldgen/structure_set"/(identifier+".json")).read_text(encoding="utf-8"))
   self.assertEqual(structure["type"],"minecraft:jigsaw")
   self.assertEqual(structure["start_pool"],"originalverse:"+identifier+"/start")
   self.assertEqual(structure["project_start_to_heightmap"],"WORLD_SURFACE_WG")
   self.assertEqual(structure["size"],1)
   self.assertEqual(pool["elements"][0]["element"]["element_type"],"minecraft:single_pool_element")
   self.assertEqual(pool["elements"][0]["element"]["location"],"originalverse:"+identifier)
   placement=structure_set["placement"]
   self.assertEqual(placement["type"],"minecraft:random_spread")
   self.assertGreater(placement["spacing"],placement["separation"])
   data=gzip.decompress((root/"structures"/(identifier+".nbt")).read_bytes())
   self.assertEqual(data[0],10,"NBT root must be a compound")
   self.assertIn(b"DataVersion",data)
   self.assertIn(struct.pack(">i",3465),data)
   self.assertIn(b"minecraft:",data)
   self.assertIn(b"originalverse:",data)
  creature_nbt=gzip.decompress((root/"structures/mycelial_nest.nbt").read_bytes())
  self.assertIn(b"spore_walker",creature_nbt)
  self.assertIn(b"thorn_crawler",creature_nbt)
  arena_nbt=gzip.decompress((root/"structures/void_arena.nbt").read_bytes())
  self.assertIn(b"void_sentinel",arena_nbt)
  java=Path(__file__).resolve().parents[2]/"src/main/java/com/originalverse"
  spawn=(java/"registry/ModSpawnPlacements.java").read_text(encoding="utf-8")
  creature=(java/"entity/OriginalVerseCreature.java").read_text(encoding="utf-8")
  self.assertIn("SpawnPlacementRegisterEvent",spawn)
  self.assertIn("SpawnPlacements.Type.ON_GROUND",spawn)
  self.assertIn("finalizeSpawn",creature)
  self.assertIn("selectNaturalArchetype",creature)


 def test_player_appearance_is_rendered_and_synced_multiplayer(self):
  java=Path(__file__).resolve().parents[2]/"src/main/java/com/originalverse"
  layer=(java/"client/render/PlayerPhenotypeLayer.java").read_text(encoding="utf-8")
  cache=(java/"client/ClientPlayerAppearanceCache.java").read_text(encoding="utf-8")
  client_events=(java/"client/ClientModEvents.java").read_text(encoding="utf-8")
  network=(java/"network/NetworkHandler.java").read_text(encoding="utf-8")
  profile=(java/"domain/CharacterProfile.java").read_text(encoding="utf-8")
  tracking=(java/"PlayerProfileEvents.java").read_text(encoding="utf-8")
  for token in ("PlayerPhenotypeLayer","PlayerModel","coloredCutoutModelCopyLayerRender","EquipmentSlot"):
   self.assertIn(token,layer)
  self.assertIn("textures/entity/player/",cache)
  self.assertIn("EntityRenderersEvent.AddLayers",client_events)
  self.assertIn("ModelLayers.PLAYER_SLIM",client_events)
  self.assertIn("PlayerAppearanceMessage",network)
  self.assertIn("PacketDistributor.ALL.noArg()",network)
  self.assertIn("syncPlayerAppearance(serverPlayer)",profile)
  self.assertIn("PlayerEvent.StartTracking",tracking)
  self.assertIn("syncPlayerAppearanceTo(viewer, tracked)",tracking)


 def test_extended_combat_awakened_state_mastery_and_mobile_actions(self):
  java=Path(__file__).resolve().parents[2]/"src/main/java/com/originalverse"
  actions=(java/"combat/CombatAction.java").read_text(encoding="utf-8")
  service=(java/"combat/CombatService.java").read_text(encoding="utf-8")
  state=(java/"domain/CombatState.java").read_text(encoding="utf-8")
  network=(java/"network/NetworkHandler.java").read_text(encoding="utf-8")
  client=(java/"client/OriginalVerseClient.java").read_text(encoding="utf-8")
  client_data=(java/"client/ClientCombatData.java").read_text(encoding="utf-8")
  command=(java/"command/OriginalVerseCommands.java").read_text(encoding="utf-8")
  for action in ("TECHNIQUE_ONE","TECHNIQUE_TWO","TECHNIQUE_THREE","AWAKENING","DASH","GUARD_TOGGLE"):
   self.assertIn(action,actions)
   self.assertIn("case "+action,service)
  for token in ("activateAwakening","awakening_until","masteryLevel","masteryMultiplier"):
   self.assertIn(token,state)
  self.assertIn('setCooldown(player, "awakening", 1200)',state)
  self.assertIn('getGameTime() + 200L',state)
  self.assertIn("CombatState.isAwakened(player)",network)
  self.assertIn("CombatState.masteryLevel(player)",network)
  self.assertIn("AWAKENED",client)
  self.assertIn("disciplineLabel",client)
  self.assertIn("GLFW.GLFW_KEY_V",client)
  self.assertIn("GLFW.GLFW_KEY_G",client)
  self.assertIn("boolean awakened",client_data)
  self.assertIn("ClientCombatData.awakened",client)
  self.assertIn("CombatState.masteryLevel(player)",command)


 def test_energy_disciplines_use_independent_persistent_reserves(self):
  java=Path(__file__).resolve().parents[2]/"src/main/java/com/originalverse"
  discipline=(java/"domain/EnergyDiscipline.java").read_text(encoding="utf-8")
  profile=(java/"domain/CharacterProfile.java").read_text(encoding="utf-8")
  state=(java/"domain/CombatState.java").read_text(encoding="utf-8")
  catalog=(java/"domain/CharacterCatalog.java").read_text(encoding="utf-8")
  commands=(java/"command/OriginalVerseCommands.java").read_text(encoding="utf-8")
  screen=(java/"client/screen/CharacterCreationScreen.java").read_text(encoding="utf-8")
  network=(java/"network/NetworkHandler.java").read_text(encoding="utf-8")
  hud=(java/"client/OriginalVerseClient.java").read_text(encoding="utf-8")
  client_state=(java/"client/ClientCombatData.java").read_text(encoding="utf-8")
  resource_catalog=json.loads((Path(__file__).resolve().parents[2]/"data/catalogs/energy_disciplines.json").read_text(encoding="utf-8"))
  ids=[entry["id"] for entry in resource_catalog]
  self.assertEqual(len(ids),13)
  self.assertEqual(len(set(ids)),13)
  for identifier in ids:
   self.assertIn(identifier,discipline)
  for token in ("energyDiscipline","withEnergyDiscipline","putString(\"energy_discipline\""):
   self.assertIn(token,profile)
  for token in ("discipline_pools_v1","energy_","activeDiscipline","energy(Player player, String discipline)",
                "disciplinePoolSummary","energyCost","hasDisciplineAffinity","restoreEnergy"):
   self.assertIn(token,state)
  self.assertIn('tag.remove("energy")',state)
  self.assertIn('tag.putBoolean("discipline_pools_v1", true)',state)
  self.assertIn('Commands.literal("discipline")',commands)
  self.assertIn('Commands.literal("disciplines")',commands)
  self.assertIn("energyDisciplineIds()",catalog)
  self.assertIn("screen.originalverse.energy_discipline",screen)
  self.assertIn('sendCommand("originalverse discipline " + currentDiscipline())',screen)
  self.assertIn("CombatState.activeDiscipline(player)",network)
  self.assertIn("disciplineId",network)
  self.assertIn("ClientCombatData.disciplineId",hud)
  self.assertIn("String disciplineId",client_state)
  generator=(Path(__file__).resolve().parents[2]/"tools/generate_resource_pack.py").read_text(encoding="utf-8")
  self.assertIn("screen.originalverse.energy_discipline",generator)

if __name__=="__main__": unittest.main()
