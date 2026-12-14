# OriginalVerse 0.3.0 — Natural ecology and world generation

## Runtime target

- Minecraft Java Edition 1.20.1
- Forge 47.4.28
- Java 17
- GeckoLib Forge 4.8.6

## Natural creature ecology

The mod registers nine Forge biome modifiers under:

`data/originalverse/forge/biome_modifier/`

They use the stock `forge:add_spawns` codec and add the single registered entity type `originalverse:creature` to curated vanilla biome lists. Spawn placement is registered on the mod event bus as ground-based with `MOTION_BLOCKING_NO_LEAVES` and the vanilla monster spawn predicate.

Because all 24 creature archetypes share one registered EntityType, the server chooses the archetype during `MobSpawnEvent.FinalizeSpawn`. `CreatureSpawnDirector` reads the biome registry key and selects from a biome-specific pool. Boss archetypes are not in the common pool and are selected only by a separate 1% roll for biome groups that have a corresponding boss. The selected ID is synchronized by the entity's existing synced data and saved in entity NBT.

Common creatures are allowed to despawn. Boss archetypes are persistent. OriginalVerse creatures do not inherit zombie sunlight burning or drowned conversion.

### Biome mapping

| Biome group | Common archetypes | Rare encounter |
|---|---|---|
| Badlands | Cinder Mite | Ash Colossus |
| Stony/jagged/frozen peaks | Glass Stag | Prism Matriarch |
| Dark forest / mushroom fields | Spore Walker | Mycelial Ancestor |
| Dripstone/lush/deep-dark caves | Resonant Beetle, Echo Wisp | Forgotten Oracle |
| Jungle / bamboo jungle / old-growth pine taiga | Thorn Crawler | Verdant Warden |
| Windswept and savanna highlands | Ironback Grazer, Drakelet, Storm Ray | Storm Herald |
| Meadow / plains / flower forest | Lumen Moth | No boss pool |
| Taiga / grove / snowy slopes | Hollow Stalker, Echo Wisp | Forgotten Oracle |
| End highlands / midlands / small islands | Rift Hound | Void Sentinel |

The aquatic Trench Maw, Salt Harvester and Abyssal Leviathan are intentionally not included in these ground spawn modifiers. They need dedicated water navigation, water spawn placement and aquatic animation/behavior before they can be safely spawned naturally.

## Natural structures

The build task `generateOriginalVerseWorldgen` creates four compressed Java structure NBT templates and the matching data-driven JSON resources. The generated files are included in the mod JAR via the generated resource source set.

Each structure has:
- one NBT template under `data/originalverse/structures/`;
- a single-element template pool under `data/originalverse/worldgen/template_pool/`;
- a Jigsaw structure definition under `data/originalverse/worldgen/structure/`;
- a random-spread placement under `data/originalverse/worldgen/structure_set/`.

All four are single-piece structures in this milestone. Their StructureSets have separate salts, spacing and separation. Their biome lists restrict generation to selected vanilla biomes. Jigsaw depth is one; there are no connected room/wing pieces or recursive corridors yet.

The existing operator command system remains available for controlled placement and testing. Natural structures are intended for new chunks; existing chunks are not retroactively populated.

## Validation and limits

Python contract tests verify:
- nine biome modifier files parse as JSON and contain bounded spawn group sizes;
- each modifier references the registered OriginalVerse creature entity;
- spawn placement and natural-spawn archetype selection are wired into the Java runtime;
- four Jigsaw structure definitions reference matching template pools;
- each StructureSet uses random spread with spacing greater than separation;
- each generated NBT template is gzip-compressed and has a valid compound root signature.

Forge compilation verifies Java and resource processing. Neither CI nor JSON/NBT contract tests prove that a structure is visually attractive on every terrain slope, that spawn frequency is balanced in a real world, or that all biome placements are collision-free. Those require a Minecraft client/server smoke test in newly generated chunks.

## Research basis

The implementation follows the Forge 1.20.1 biome modifier and spawn placement APIs, and the Java Edition Jigsaw/template-pool/StructureSet data format. References:
- Forge BiomeModifier API: https://docs.minecraftforge.net/en/1.20.1/
- Forge 1.20.1 BiomeModifier reference: https://mcstreetguy.github.io/ForgeJavaDocs/1.20.1-latest/net/minecraftforge/common/world/BiomeModifier.html
- Forge 1.20.1 SpawnPlacementRegisterEvent reference: https://mcstreetguy.github.io/ForgeJavaDocs/1.20.1-latest/net/minecraftforge/event/entity/SpawnPlacementRegisterEvent.html
- Java 1.20.1 vanilla structure example: https://mcasset.cloud/1.20.1/data/minecraft/worldgen/structure/village_plains.json
- Java Jigsaw structure format: https://minecraft.wiki/w/Tutorial:Custom_structures
- Java structure NBT format: https://pt.minecraft.wiki/w/Formato_de_arquivo_do_bloco_de_estrutura
