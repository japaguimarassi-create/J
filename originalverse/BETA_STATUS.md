# OriginalVerse 0.3.0 Beta — status

Target: Minecraft Java Edition 1.20.1, Forge 47.4.28, Java 17 and GeckoLib Forge 4.8.6.

## Implemented on the 0.3.0 expansion branch

### Characters and appearance
- 18 playable species, lineage slots and 18 compatible hybrid pairs with four phenotype variants each.
- Persistent character profile for species, lineages, hybrid phenotype, class and profession.
- Player phenotype skin layer registered on both standard and slim PlayerRenderers.
- Server-to-client texture identity synchronization on profile save, login and player tracking.
- Armor masks the corresponding parts of the skin overlay.
- Appearance is a texture layer; unique anatomical meshes, transformations and accessory attachment layers remain future visual work.

### Combat and progression
- Basic melee combo system, server-side energy and stamina, frontal guard and directional dash.
- Three server-authoritative techniques: short-range strike, forward energy wave and radial area burst.
- Ten-second Awakening state with resource costs, cooldown and temporary damage bonus.
- Training-derived mastery from level 0–10, with a 2.5% combat multiplier per level.
- HUD synchronization includes energy, stamina, combo, guard, awakening and mastery.
- HUD action tiles support mouse/touch interaction as well as configurable keyboard mappings.
- Thirteen independent, persistent energy reserves are implemented. The selected discipline is changed through character creation or `/originalverse discipline <id>`; `/originalverse disciplines` lists all reserves. Only the active reserve regenerates, and legacy energy migrates into the active pool.

### NPCs, creatures and world
- 20 NPC archetypes with role-specific actions and GeckoLib models.
- 24 hostile creature archetypes with their own textures/geometry files, size profiles, effects and boss attack telegraphs.
- Fourteen non-boss creature archetypes selected by biome during natural spawn finalization; bosses are excluded from ordinary spawn selection.
- Four NBT structure templates with jigsaw template pools and random-spread structure sets.
- Existing operator commands for spawning NPCs/creatures and building/testing the structure blueprints remain available.

### Visual assets
- 44 archetype geometry files generated from 12 creature-family and six NPC-role templates.
- Idle, walk, attack, hurt, special and NPC greeting animation clips.
- 320 original PNG textures across blocks, items, player species/hybrids, NPCs and creatures.
- HD pack generation: entity textures 512 px, block/item textures 128 px, explicit per-face UV mapping scaled with texture dimensions.
- Models are original procedural first-pass rigs; hand-sculpted Blockbench refinements for every archetype remain planned.

## Remaining work

- Fully unique mechanical behavior, techniques and progression for each of the 13 disciplines; separate energy reserves and species-affinity bonuses are implemented, but the full discipline-specific combat identity remains planned.
- Species-specific anatomy as real live model geometry: tails, wings, horns, body types, facial options and hybrid-specific attachments.
- Fully sculpted Blockbench models and deeper animation sets per archetype.
- Armor/accessory render layers that integrate with species geometry.
- Additional class/weapon combo trees, transformations, boss phases, quest chains, reputation and regional ecology.
- In-game client/server QA, multiplayer tests, balancing and performance profiling.
- Further world-generation playtesting for structure terrain fit, spacing and biome distribution.

## Validation policy

CI green means automated data/resource tests and the Forge Java build pass. It does not prove the resource pack's art looks correct in every lighting condition, that every jigsaw structure places correctly in an actual world, or that gameplay is balanced. Those require a live Minecraft playtest.

The 0.3.0 work is isolated in its own feature branch and draft PR. The existing base branch and `main` are not merged or modified.
