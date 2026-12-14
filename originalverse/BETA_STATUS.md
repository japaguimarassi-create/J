# OriginalVerse 0.3.0 — Beta status

## Implemented and validated in source

- Forge 1.20.1 project, 48 registered blocks, 24 registered items and a dedicated creative tab.
- 18 species definitions with four lineage slots each; 13 energy disciplines.
- 32 classes and 24 professions, kept independent from species and ancestry.
- 18 approved hybrid pairs with four phenotype variants each.
- Persistent player profile stored in Forge player NBT and copied on player replacement.
- Commands for species selection, hybrid ancestry, class, profession, profile inspection and clearing.
- Server-side validation of IDs, lineage slots, hybrid compatibility and phenotype IDs.
- Attribute preview for pure and hybrid ancestry.
- Runtime JSON catalogs embedded by the resource generator, with startup consistency checks.
- 320 deterministic PNG assets, including 24 creature textures, with automated resource/catalog contract tests.
- Server-side combat resources, combos, two usable techniques, frontal guard, dash and attribute application.
- Registered NPC and hostile creature entities with GeckoLib 4.8.6 renderers, 24 creature-archetype geo models and 20 NPC-archetype geo models, generated from twelve creature-family templates and six NPC-role templates, idle/walk/attack/hurt/special/wave animation clips, NPC dialogue actions and archetype-driven enemy effects.

## Explicitly not implemented yet

- Automatic phenotype-aware player rendering; the species and hybrid skin variants are generated assets but are not yet applied to the live player model.
- Per-discipline independent energy pools, deep attribute progression, advanced weapon/style combo trees and transformations.
- Hand-authored Blockbench refinement for the 44 procedurally generated archetype models.
- Layered armor, hair, horns, tails, wings, accessories and held-equipment rendering.
- Player phenotype renderer, layered armor/accessory rendering, aquatic creature locomotion, independent discipline resource pools, reputation and long quest chains.
- Full in-game visual QA and final gameplay balance.

The expansion catalogs are authored data; they are not claims that every entry is already active in gameplay. CI success verifies source tests, Forge compilation and packaging. It does not prove in-game balance, multiplayer presentation or a complete gameplay loop.

## Next runtime milestones

1. Client profile synchronization and a phenotype-aware player renderer.
2. Attributes connected to actual entity attributes and energy progression.
3. Separate resource economies and mastery for each energy discipline, weapon styles and skill progression.
4. Multi-piece modular structures, aquatic spawning/AI, quest chains, save-data migration/versioning and server configuration.


## Runtime milestone — combat, NPCs and enemies

The current branch adds basic attack combos, two server-authoritative techniques, frontal guard, dash, persistent energy/stamina, client HUD synchronization and base attribute modifiers.

NPCs are spawned by administrators with \`/originalverse spawn npc <id>\`. Right-click opens role-specific actions. The hunt contract tracks three kills of OriginalVerse creature entities. Hostile archetypes are spawned with \`/originalverse spawn creature <id>\`; each has an ID, texture, size profile, signature hit effect, and boss-sized archetypes have a telegraphed area attack.

Still pending: separate runtime reserves for each energy discipline, hand-authored Blockbench refinement, player phenotype renderer, accessory/armor layers, aquatic creature AI/spawning, multi-piece modular structures, weapon-specific hitboxes/styles, deeper boss phases, quest chains and a complete balance pass.


## Estruturas da beta

Quatro plantas físicas construíveis estão catalogadas e integradas: posto de fronteira (guarda + mentor), ninho micelial (três criaturas), arena do Void Sentinel (chefe) e santuário Lumen (curandeiro). Podem ser listadas com `/originalverse structures` e construídas por operadores com `/originalverse structure <id>`.

A construção manual valida altura, limite do mundo e chunks já carregados. A 0.3.0 acrescenta também geração natural por Jigsaw/StructureSets em biomas específicos, para chunks novos.


## Structure blueprint milestone

Four physical structures are cataloged and implemented: Frontier Outpost, Mycelial Nest, Void Arena and Lumen Shrine. They remain available through operator commands and now also have single-piece NBT templates, Jigsaw definitions, template pools and StructureSets for natural generation in selected biomes.


## GeckoLib 4 visual milestone — Java Edition

The 0.2.0 branch now declares GeckoLib 4.8.6 as a required Forge 1.20.1 dependency and replaces the shared vanilla NPC/creature render models with GeckoLib GeoEntity renderers. Each of the 24 creature archetypes and 20 NPC archetypes now loads its own geometry file, generated from 12 creature-family and six NPC-role templates with individual silhouette details. Animation resources include idle, walk, attack, hurt, special and NPC wave clips. The asset generator exports these files into both the built mod resources and the external resource pack.

The HD pack scales entity textures to 512 px and block/item textures to 128 px, applies restrained deterministic micrograin to block/item surfaces, and converts shorthand box UVs into explicit per-face rectangles with UV origins and uv_size scaled to the PNG atlas. This is procedural material finishing, not hand-painted new artwork.

Not yet verified in a live Minecraft client: final in-game model proportions, animation blending, player appearance rendering and all role/family-specific silhouettes. CI success only confirms the automated build and packaging steps.


## 0.3.0 — Natural ecology and world generation

- Nine Forge biome modifiers add the shared OriginalVerse creature entity to selected vanilla biome lists.
- Spawn placement is registered as ground-based with the vanilla monster spawn rule.
- Natural spawn finalization selects an archetype from a biome-aware weighted pool; rare boss entries are separated from common pools.
- Common creatures are not forced persistent; boss archetypes are marked persistent.
- Four structure templates are generated as compressed NBT at build time, with one-piece Jigsaw pools and independent random-spread StructureSets.
- Structure biomes and creature biomes are vanilla biome IDs. This milestone does not add custom biome generation.
- Aquatic creature archetypes remain excluded from natural spawning until water navigation and water spawn placement are implemented.

CI contract tests validate biome modifier JSON, spawn rule wiring, worldgen structure JSON, template pool references, structure-set spacing, and NBT root signatures. This does not replace in-game validation in newly generated chunks.
