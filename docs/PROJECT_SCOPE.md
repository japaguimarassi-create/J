# Arsenal Anomaly — Project Scope

## Fixed target
- Minecraft Java 1.20.1
- Forge 47.4.26
- Java 17
- Mod ID: arsenalanomaly
- No required third-party mod dependencies.

## Base game systems
- Independent server-authoritative hand-to-hand combat with combo timing, hit interruption and configurable damage.
- Twelve registered firearms, four ammunition types, magazines, semi/full-auto fire, spread, recoil and shotgun pellet patterns.
- Injury simulation with body-region trauma, blood reserve, bleeding, shock, incapacitation, treatment and safe recovery.
- Two human NPC factions only: Bandits and Police, with firearm behavior and police stabilization.
- Datapack-driven vengeance consequence pipeline, retained as a modular post-death system.
- Vanilla entities use conservative generic profiles; no unsupported anatomy or species is guessed.

## Optional JJK compatibility
Jujutsu Craft is detected by mod ID `jujutsucraft`. The base mod remains fully playable if JJK is absent. No JJK classes are linked from core packages and no JJK jar is bundled.

When JJK is present, the integration enables the cursed-energy imbuement configuration for punches and Arsenal Anomaly weapons. Because Jujutsu Craft's internal energy API is not publicly documented in this project, the current implementation uses an Arsenal-owned configurable fallback reservoir rather than reflecting into undocumented fields. A future native bridge may replace this fallback only after a stable supported API is verified.

The vengeance engine remains data-driven. Canonical mappings must use exact registered entity IDs from the installed JJK version/add-ons; no entity IDs or lore eligibility rules are fabricated.

## Explicit exclusions
- No Dragon Ball / DragonMineZ code or compatibility.
- No compatibility targets for other franchises or mods.
- No new biomes, structures, generated buildings or world-generation content.
- No mandatory JJK dependency.
