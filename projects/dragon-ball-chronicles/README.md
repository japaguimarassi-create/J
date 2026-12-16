# Dragon Ball: Chronicles — Standalone Edition

Minecraft 1.20.1 · Forge 47.4.28 · Java 17

An all-in-one fan project in which the player is an independent observer of Dragon Ball history. The player does not replace Goku or the central cast and does not overwrite fixed canon outcomes. Gameplay focuses on parallel missions, exploration, training, civilian rescue, research, and witnessing historical events.

## Standalone policy
Runtime dependency: Minecraft + Forge only. No DragonMineZ, DMZ Super, GeckoLib, TerraBlender, FTB Quests, or ExtraQuests dependency. Animation playback, mission definitions, progression, HUD, and campaign data are designed as internal systems.

## Canon coverage policy (checked 2026-12-16)
Separate continuity tracks are maintained for:
- Dragon Ball Classic and Z manga storyline
- Z anime-only material
- Z theatrical films (separate film continuity)
- Super anime and films
- Super manga, through numbered chapter 104
- Daima
- GT (alternate continuity)

The Super manga has no published chapter 105 as of 2026-12-16. The 2026 Toyotarou short promotional manga is supplemental material, not a numbered continuation. Do not fabricate future chapters or unannounced story outcomes.

## Content data
- `src/main/resources/data/chronicle/chronicle_campaign_v2.json`: chapter and continuity registry
- `characters.json`: character roster and profile metadata
- `worlds.json`: world/planet/dimension registry
- `boss_encounters.json`: boss encounter metadata
- `missions.json`: observer mission templates
- `forms_v2.json`: transformation requirements and multipliers
- `techniques_v2.json`: technique catalog and Ki costs

## Implementation roadmap
1. Complete runtime systems and campaign data loaders.
2. Build the independent world/planet travel and instance system.
3. Add character models, animation sets, boss AI, and cinematic event director.
4. Add story missions, dialogue, journal, and timeline UI.
5. Add validation, Forge build, and in-game testing.

All original code and data are project work. Dragon Ball characters, settings, and trademarks belong to their respective rights holders.