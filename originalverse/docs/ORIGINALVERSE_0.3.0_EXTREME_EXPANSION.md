# OriginalVerse 0.3.0 — Extreme Expansion

## Target
- Minecraft Java Edition 1.20.1
- Forge 47.4.28
- Java 17
- GeckoLib Forge 4.8.6

## Delivered systems

### Multiplayer character appearance
- Species and hybrid skins are attached as a render layer to both vanilla player model variants (standard and slim).
- The layer copies the current player pose and animation state.
- The skin identity is synced by UUID from server to clients after profile saves, login and player tracking.
- Armor-covered parts are hidden in the skin overlay so the normal armor renderer remains visible.
- This is a skin layer, not a bespoke anatomical player rig.

### Combat 0.3
| Action | Input | Cost | Cooldown / duration | Effect |
|---|---|---:|---:|---|
| Technique I | R | 16 energy | 18 ticks | Short cone strike, up to 3 visible targets |
| Technique II | F | 34 energy | 75 ticks | Forward energy wave, up to 4 targets |
| Technique III | V | 50 energy | 200 ticks | Radial burst, up to 6 nearby targets, brief slow |
| Awakening | G | 60 energy + 35 stamina | 200-tick duration; 1,200-tick cooldown | 1.5x combat output while active |
| Guard | C | 8 initial stamina | up to 120 ticks | Front-facing damage reduction with stamina drain |
| Dash | X | 22 stamina | 30 ticks | Directional evade |

Combat actions are requests to the server. Costs, cooldowns, target filtering, damage, effects and state are resolved on the server. The HUD receives energy, stamina, combo, guard, awakening, active energy discipline and mastery state.

### Thirteen independent energy reserves
- Each of the 13 disciplines has an independent persistent NBT reserve.
- The active reserve is selected in character creation or via `/originalverse discipline <id>`.
- `/originalverse disciplines` lists current and maximum energy for all 13 reserves.
- Only the active discipline regenerates. Switching does not erase inactive reserves.
- Older saves migrate their former shared energy value into the active discipline; other pools start partially charged.
- Species/hybrid affinities grant +10 maximum capacity, 10% technique-cost discount and +1 energy per regeneration interval for matching disciplines.
- The HUD displays the current discipline beside mastery.

### Mastery progression
- Training points are persistent in player NBT.
- Successful basic hits add 1 point.
- Successful techniques add 3–5 points when they hit a target.
- Awakening activation adds 5 points.
- Mentor training adds training points through the existing NPC interaction.
- Mastery levels run from 0 to 10, one level per 100 training points.
- Each mastery level increases combat output by 2.5%.

### Natural creatures
- The Forge biome modifier adds OriginalVerse creature spawn entries to Overworld biomes.
- Spawn finalization selects a non-boss catalog archetype according to the biome family.
- Boss archetypes remain reserved for set-piece encounters and do not enter the ordinary natural spawn selection.
- Natural creatures are not made persistent, allowing normal mob despawning; command/structure encounters remain persistent.

### Natural structures
Four structure templates are generated as compressed NBT and integrated with jigsaw pools and random-spread structure sets:
- Frontier Outpost
- Mycelial Nest
- Void Arena
- Lumen Shrine

The data is generated from original blueprints and entity NBT. Structure placement, ground adaptation, spawn positions, rates and entity loading still require a live world test.

### HD assets
- Original player, NPC, creature, block and item texture art is preserved.
- Entity PNGs are scaled to 512 px and block/item PNGs to 128 px.
- Automatic cuboid UVs are expanded into six face rectangles, and both UV coordinates and face sizes are scaled with the atlas.
- The HD operation uses nearest-neighbour interpolation. It preserves pixels but does not add manually painted detail.

## Automated validation
The contract tests check:
- All 44 GeckoLib archetype models and animation resources.
- Player appearance layer registration and packet synchronization.
- Natural creature spawn modifier and spawn placement registration.
- Four jigsaw structures, template pools, structure sets and decompressed NBT entity identifiers.
- HD texture dimensions and explicit per-face UV mappings.
- Combat actions, awakening duration/cooldown, mastery and HUD controls.

Forge CI compiles the Java mod and packages the artifacts after the contract tests pass.

## Limitations that remain
- The player still uses Minecraft's humanoid skeleton; species-specific live tails, wings, horns, face shapes and body proportions need dedicated geometry and attachment layers.
- The 44 mob models are first-pass procedural rigs, not 44 individually hand-authored Blockbench projects.
- Each discipline has its own reserve and switching system. Fully unique mechanics/technique trees per discipline are still planned.
- World generation and rendering need live single-player and dedicated-server playtesting.
- Balance, advanced boss phases, regional progression, reputation, quests, weapon styles, and final art refinement remain future milestones.

CI success is not equivalent to a manual in-game verification.
