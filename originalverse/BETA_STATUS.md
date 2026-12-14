# Beta 0.0.1 status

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

- Automatic player-skin rendering or client-side profile synchronization.
- Per-discipline independent energy pools, deep attribute progression and advanced weapon/style combo trees.
- Independent runtime pools for each of the 13 disciplines, weapon-specific hitboxes/style trees, skill trees and transformations.
- Natural biome spawning and jigsaw/worldgen structures, reputation and long quest chains, individual Blockbench geometry for every single creature/NPC archetype (current models are grouped by family/role), player phenotype renderer, and final recipe/balance pass.

The expansion catalogs are authored data; they are not claims that every entry is already active in gameplay. CI success verifies source tests, Forge compilation and packaging. It does not prove in-game balance, multiplayer presentation or a complete gameplay loop.

## Next runtime milestones

1. Client profile synchronization and custom player renderer that applies the selected base/hybrid skin.
2. Attributes connected to actual entity attributes and energy progression.
3. Separate resource economies and mastery for each energy discipline, weapon styles and skill progression.
4. Natural biome spawn rules, jigsaw structures, quest chains, save-data migration/versioning and server configuration.


## Runtime milestone — combat, NPCs and enemies

The current branch adds basic attack combos, two server-authoritative techniques, frontal guard, dash, persistent energy/stamina, client HUD synchronization and base attribute modifiers.

NPCs are spawned by administrators with \`/originalverse spawn npc <id>\`. Right-click opens role-specific actions. The hunt contract tracks three kills of OriginalVerse creature entities. Hostile archetypes are spawned with \`/originalverse spawn creature <id>\`; each has an ID, texture, size profile, signature hit effect, and boss-sized archetypes have a telegraphed area attack.

Still pending: separate runtime reserves for each energy discipline, hand-sculpted Blockbench refinements, player phenotype renderer, accessory/armor layers, natural biome spawning and structures, a phenotype-aware live player renderer, natural biome spawning and structures, weapon-specific hitboxes/styles, deeper boss phases, quest chains and a complete balance pass.


## Estruturas da beta

Quatro plantas físicas construíveis estão catalogadas e integradas: posto de fronteira (guarda + mentor), ninho micelial (três criaturas), arena do Void Sentinel (chefe) e santuário Lumen (curandeiro). Podem ser listadas com `/originalverse structures` e construídas por operadores com `/originalverse structure <id>`.

A construção valida altura, limite do mundo e chunks já carregados. Worldgen natural e distribuição por bioma não estão incluídos nesta etapa.


## Structure blueprint milestone

Four operator-built physical structures are now cataloged and implemented: Frontier Outpost, Mycelial Nest, Void Arena and Lumen Shrine. They place blocks and spawn their assigned NPCs or enemies. They are constructed by `/originalverse structure <id>` after listing with `/originalverse structures`. Natural biome distribution is not part of this milestone.


## GeckoLib 4 visual milestone — Java Edition

The 0.2.0 branch now declares GeckoLib 4.8.6 as a required Forge 1.20.1 dependency and replaces the shared vanilla NPC/creature render models with GeckoLib GeoEntity renderers. Each of the 24 creature archetypes and 20 NPC archetypes now loads its own geometry file, generated from 12 creature-family and six NPC-role templates with individual silhouette details. Animation resources include idle, walk, attack, hurt, special and NPC wave clips. The asset generator exports these files into both the built mod resources and the external resource pack.

The HD pack scales entity textures to 512 px and block/item textures to 128 px, and scales the geo model UV coordinates to keep the texture mapping aligned. This is a resolution-preserving pass, not a claim that nearest-neighbour scaling creates newly painted detail.

Not yet verified in a live Minecraft client: final in-game model proportions, animation blending, player appearance rendering and all role/family-specific silhouettes. CI success only confirms the automated build and packaging steps.
