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
- Registered NPC and hostile creature entity types, renderers, NPC dialogue actions and archetype-driven enemy effects.

## Explicitly not implemented yet

- Automatic player-skin rendering or client-side profile synchronization.
- Per-discipline independent energy pools, deep attribute progression and advanced weapon/style combo trees.
- Energy-resource gameplay, techniques, combat styles as active combat logic, skill trees or transformations.
- Quests/reputation, custom NPC entity AI, advanced world generation, recipe/balance pass, animated models or custom 3D geometry.

The expansion catalogs are authored data; they are not claims that every entry is already active in gameplay. CI success verifies source tests, Forge compilation and packaging. It does not prove in-game balance, multiplayer presentation or a complete gameplay loop.

## Next runtime milestones

1. Client profile synchronization and custom player renderer that applies the selected base/hybrid skin.
2. Attributes connected to actual entity attributes and energy progression.
3. Class/profession progression and gameplay hooks, independently balanced.
4. Save-data migration/versioning, character creation UI and server configuration.


## Runtime milestone — combat, NPCs and enemies

The current branch adds basic attack combos, two server-authoritative techniques, frontal guard, dash, persistent energy/stamina, client HUD synchronization and base attribute modifiers.

NPCs are spawned by administrators with \`/originalverse spawn npc <id>\`. Right-click opens role-specific actions. The hunt contract tracks three kills of OriginalVerse creature entities. Hostile archetypes are spawned with \`/originalverse spawn creature <id>\`; each has an ID, texture, size profile, signature hit effect, and boss-sized archetypes have a telegraphed area attack.

Still pending: separate runtime reserves for each energy discipline, unique 3D silhouettes and animations, natural biome spawning and structures, weapon-specific hitboxes/styles, boss phases, quest chains and a complete balance pass.


## Estruturas da beta

Quatro plantas físicas construíveis estão catalogadas e integradas: posto de fronteira (guarda + mentor), ninho micelial (três criaturas), arena do Void Sentinel (chefe) e santuário Lumen (curandeiro). Podem ser listadas com `/originalverse structures` e construídas por operadores com `/originalverse structure <id>`.

A construção valida altura, limite do mundo e chunks já carregados. Worldgen natural e distribuição por bioma não estão incluídos nesta etapa.
