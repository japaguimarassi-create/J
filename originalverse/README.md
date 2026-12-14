# OriginalVerse — Java Edition 0.3.0 Beta

Minecraft Java Edition **1.20.1** · Forge **47.4.28** · Java **17** · GeckoLib Forge **4.8.6**.

OriginalVerse is an original fantasy/action RPG sandbox. It combines playable species and lineages, hybrid ancestry, character classes, professions, combat disciplines, animated creatures, NPC civilizations, structures and regional world generation. Third-party projects are visual or conceptual references only; their assets are not bundled.

## 0.3.0 expansion

### Character visuals
- 18 species, 18 compatible hybrid pairs and four phenotype variants per hybrid pair.
- 72 base-species skins and 72 hybrid skins, plus 80 NPC and 24 creature textures.
- GeckoLib 4 renderers for all 20 NPC and 24 creature archetypes.
- A phenotype-aware player skin layer is attached to both standard and slim player renderers.
- The server sends the selected player's texture identity to other clients on profile changes, login and entity tracking.
- Armor masks the corresponding body regions of the skin overlay; the normal Minecraft armor renderers remain active.

The player layer changes the visible skin texture, not the underlying skeleton or body proportions. Species-specific anatomy, player wings/tails/horns as live model parts, equipment layers and transformation models are still planned.

### Combat and progression
- Left-click: vanilla basic melee attacks; successful hits build a combo.
- **R — Technique I:** short-range strike, 16 energy, 18-tick cooldown, up to three targets.
- **F — Technique II:** forward energy wave, 34 energy, 75-tick cooldown, up to four targets.
- **V — Technique III:** radial energy burst, 50 energy, 200-tick cooldown, up to six nearby targets; applies a short slow.
- **G — Awakening:** spends 60 energy and 35 stamina, lasts 200 ticks (10 seconds), then enters a 1,200-tick (60-second) cooldown. During awakening, combat damage is multiplied by 1.5.
- **C — Guard:** frontal damage reduction, initial stamina cost and stamina drain while held active.
- **X — Dash:** directional evade, 22 stamina, 30-tick cooldown.
- **K — Character screen** and **J — HUD toggle**. The character screen also lets you choose the active energy discipline.

Training contributes to mastery from level 0 to 10. Each level adds 2.5% to the combat output multiplier. Successful melee hits, techniques, awakening and mentor training contribute training points. Energy and stamina, cooldowns, target checks and damage are validated on the server. The six action tiles are also clickable in the HUD for touch-oriented clients.

The 13 energy disciplines now have **13 independent persistent reserves**. The selected discipline is managed from the character creation screen or with `/originalverse discipline <id>`; `/originalverse disciplines` lists every reserve. Only the active reserve regenerates, and switching disciplines does not erase the others. Older saves migrate their previous common energy value into the active discipline; inactive pools begin partially charged.

Species and hybrid ancestry grant affinity bonuses to their matching disciplines: +10 maximum capacity, 10% lower technique cost and +1 extra energy per regeneration tick. Not every discipline has a species affinity. The HUD shows the active discipline alongside its current mastery.

### Natural creatures and structures
- Fourteen non-boss creature archetypes can spawn naturally. The selected archetype is chosen from the biome family during natural spawn finalization.
- Boss archetypes are deliberately excluded from ordinary natural spawns.
- Four physical structure templates are generated as Minecraft structure NBT and wired to jigsaw template pools and structure sets:
  - `frontier_outpost`: frontier guard and rune scholar.
  - `mycelial_nest`: three hostile creatures.
  - `void_arena`: Void Sentinel encounter.
  - `lumen_shrine`: Spirit Medic.
- The administrator structure command remains available for testing and controlled construction.

Natural structure placement uses random-spread structure sets and biome allowlists. World generation is configured as data-driven Minecraft/Forge resources; actual placement frequency and terrain fit still need a live world-generation playtest.

### GeckoLib models and resource pack
- 44 individual model files: 24 creature archetypes and 20 NPC archetypes.
- 12 creature-family and six NPC-role rig templates generate the first-pass geometry and archetype silhouette details.
- Idle, walk, attack, hurt, special and greeting/wave animation clips.
- 320 original PNG assets: 48 blocks, 24 items, 72 species skins, 72 hybrid skins, 80 NPC skins and 24 creature textures.
- HD resource pack: entity textures scaled to 512 px; block/item textures to 128 px. Automatic box UVs are converted to explicit face mappings and scaled together with the texture atlas.

The 44 rigs are procedural original models, not 44 individually hand-sculpted Blockbench projects. Nearest-neighbour upscaling preserves existing pixel art; it does not invent painted detail.

## Controls

| Input | Action |
|---|---|
| Left-click | Basic melee attack / combo |
| R | Technique I |
| F | Technique II |
| V | Technique III |
| G | Awakening |
| C | Guard |
| X | Dash |
| K | Character creation |
| J | Toggle HUD |

Controls can be remapped in **Options → Controls → OriginalVerse**. Touch tiles are arranged as two rows of three: R/F/V and G/C/X.

## Commands

- `/originalverse catalog`
- `/originalverse profile`
- `/originalverse choose <species_id> <lineage_slot>`
- `/originalverse hybrid <primary_id> <primary_slot> <secondary_id> <secondary_slot> <phenotype>`
- `/originalverse class <class_id>`
- `/originalverse profession <profession_id>`
- `/originalverse clear`
- `/originalverse combat`
- `/originalverse quest`
- `/originalverse structures`
- `/originalverse structure <id>` (operator/admin)
- `/originalverse spawn npc <id>` (operator/admin)
- `/originalverse spawn creature <id>` (operator/admin)

## Installation

1. Start Minecraft Java Edition 1.20.1 with Forge 47.4.28 and Java 17.
2. Install **GeckoLib Forge 4.8.6** for Minecraft 1.20.1.
3. Put the OriginalVerse 0.3.0 JAR and GeckoLib JAR in the instance's `mods` folder.
4. Put the OriginalVerse 0.3.0 resource-pack ZIP in `resourcepacks` and enable it from Resource Packs.

GeckoLib is a required external runtime dependency and is not bundled inside the mod. Do not substitute GeckoLib 5, Fabric, NeoForge or another Minecraft target version.

## Build and validation

Requirements: JDK 17, Gradle 8.8, Python 3.12 and Pillow (installed from `tools/requirements.txt`).

From the `originalverse` directory:

```bash
python -m pip install -r tools/requirements.txt
python -m unittest discover -s tools/tests -v
gradle --no-daemon clean build
```

The build generates the base resource pack, GeckoLib assets, natural-spawn modifiers, structure NBT/templates and the reobfuscated Forge JAR. The CI pipeline runs contract tests, compiles Java and uploads the artifacts.

A green CI run validates source contracts, data generation and compilation. It does not replace an in-game client/server test. Final visual proportions, actual natural structure placement rates, multiplayer animation presentation and game balance still require a Minecraft playtest.
