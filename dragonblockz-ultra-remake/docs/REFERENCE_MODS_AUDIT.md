# Uploaded reference mods — technical audit

Audit date: 2026-11-30

## Scope and method

This audit covers the 12 JAR files uploaded for the Dragon Block Z — Ultra Remake project. The inspection read `META-INF/mods.toml`, manifests, archive paths, class/resource/data counts, license metadata and selected class/resource names. It did **not** decompile classes, copy or execute third-party code, inspect private runtime behavior, or establish that a feature works in-game. Feature descriptions below combine the uploaded archive's declarations with the linked public documentation.

The goal is to identify useful design patterns and integration requirements, not to make any uploaded mod a required dependency or code base.

## Inventory

| Uploaded JAR | Declared identity/version | License metadata observed | Role and useful reference |
|---|---|---|---|
| `dragonminez-2.0.2.jar` | `dragonminez` 2.0.2 | GPL-3.0 in public repository metadata | Main modern content reference: player/race/form systems, skills, NPCs, dimensions, worldgen, structures, Dragon Balls, vehicles and combat entity families. Archive inspection found 714 classes and 2,123 asset entries. |
| `dmzsuper-1.6.1.jar` | `dmzsuper`; filename 1.6.1, `mods.toml` 1.5.1, manifest 1.6.0 | GPL-family metadata | Small extension centered on Ultra Instinct, Ultra Ego and Beerus-planet content. **Version metadata is inconsistent** and should not be used as a compatibility contract without checking the exact release. |
| `ExtraQuests-1.6.2-1.20.1-Forge.jar` | `extraquests` 1.6.2 | MIT | FTB Quests extension. Class inventory includes key/value tasks and rewards, timers and permission-related hooks. It is not an independent quest engine. |
| `ExtraLib-2.1.4-1.20.1-Forge.jar` | `extralib` 2.1.4 | MIT | General helper library with configuration, chat, item, player, command, permission and database utilities, plus many bundled utility packages. No reason to make it a DBZUR dependency. |
| `ftb-quests-forge-2001.4.18.jar` | `ftbquests` 2001.4.18 | All Rights Reserved | Reference for chapters, quests, multiple objectives/tasks and rewards. The archive exposes families for item, kill, biome, dimension, location, structure, stat, XP, advancement and custom tasks/rewards. |
| `ftb-teams-forge-2001.3.2.jar` | `ftbteams` 2001.3.2 | All Rights Reserved | Reference for parties, membership, ownership, ranks, privacy, team properties, friendly relations and membership events. |
| `ftb-chunks-forge-2001.3.6.jar` | `ftbchunks` 2001.3.6 | All Rights Reserved | Reference for chunk claims, territory permissions, protection, force-load policy, map/waypoint interfaces and claim events. |
| `ftb-essentials-forge-2001.2.4.jar` | `ftbessentials` 2001.2.4 | All Rights Reserved | Reference for homes, warps, spawn, back, random teleport, TPA and administrative utilities. Warmups/cooldowns are important gameplay and server-policy patterns. |
| `ftb-library-forge-2001.2.12.jar` | `ftblibrary` 2001.2.12 | All Rights Reserved | Shared FTB UI, configuration, icon and utility foundation. It is a dependency of the FTB suite, not a library DBZUR should adopt. |
| `FTBQuestsOptimizer-forge-2.0.5-1.20.1.jar` | `ftbqoptimizer` 2.0.5 | No standalone license declaration was confirmed in the inspected descriptor | Performance reference for reducing quest-evaluation overhead. Its mixin implementation is not a source to reproduce. |
| `geckolib-forge-1.20.1-4.8.3.jar` | GeckoLib 4.8.3 | MIT | General-purpose animated model/rendering library for entities, blocks, items and armor; includes animation controllers and timeline events. |
| `TerraBlender-forge-1.20.1-3.0.1.10.jar` | TerraBlender 3.0.1.10 | LGPL-3.0-only | Biome integration and compatible biome-region registration. It is not a universal planetary simulation or a requirement for every custom dimension. |

## Dependency relationships found in the uploaded descriptors

- DragonMineZ 2.0.2 declares GeckoLib 4.8.2 or newer as required and TerraBlender 3.0.1.7 or newer as optional.
- DMZ Super declares DragonMineZ 2.0.1-beta or newer, GeckoLib 4.8.2 or newer and TerraBlender 3.0.1.7 or newer. Its filename, manifest and `mods.toml` disagree on the DMZ Super version.
- ExtraQuests requires FTB Quests and ExtraLib; it extends their quest model.
- FTB Quests requires FTB Library, FTB Teams and Architectury; the uploaded FTB versions are a coordinated suite and should not be independently mixed.
- FTB Chunks requires FTB Library, FTB Teams and Architectury.
- FTB Essentials requires FTB Library and has optional integrations such as ranks/permissions.
- GeckoLib and TerraBlender are libraries, not stand-alone gameplay systems.

The DBZUR project intentionally has only Forge as a mandatory dependency. These external relationships are therefore documented as integration context, not adopted as the core dependency graph.

## Feature mapping to DBZUR

| Reference | DBZUR subsystem | Reimplementation target |
|---|---|---|
| DBC + DragonMineZ | Character, Progression, Ki, Forms, Combat, Techniques | Race/class identity, attributes, TP, Battle Power, training, Ki/stamina, transformations, projectiles, beams, flight, defense, NPC combat and skill progression. |
| DMZ Super | Forms, Mastery, Client visuals | Advanced form unlocks, mastery, upkeep, state transitions and visual identity. |
| FTB Quests + ExtraQuests | Story, Missions, Events | Chapter → quest → multiple objective/task records → validated rewards; counters and timers; saga prerequisites; server-side completion. |
| FTB Teams | Social | Party/team identity, leader/member roles, invitations, permissions, privacy, alliances and shared progression/rewards. |
| FTB Chunks | World / Territory | Optional territory claims, server-side protection checks, team access, force-load limits and map markers. |
| FTB Essentials | ServerServices | Configurable homes, spawn, warps, back, TPA and random travel with warmups, cancellation conditions, cooldowns and permission checks. |
| FTB Quests Optimizer | Story / event dispatch | Evaluate progress from relevant server events and indexed objectives rather than scanning every quest on every tick. |
| GeckoLib | Client / Animation adapter | Consider as an optional rendering/animation bridge for advanced actors, bosses, forms and vehicles; retain a functional core without it. |
| TerraBlender | World / Biome adapter | Consider only for compatible biome injection into supported biome sources. Keep independent planet dimensions and surface generation on the native Forge/world architecture. |
| ExtraLib | Core utilities | Recreate only small, necessary utilities using project-owned types; do not import this general-purpose library. |

## Decisions

1. The mod remains one integrated DBZUR JAR. No FTB, DMZ, ExtraLib, GeckoLib or TerraBlender JAR is required for normal gameplay.
2. The 12 uploaded JARs are feature and compatibility references only. Do not decompile, copy, bundle, shade or adapt their code/assets.
3. Implement a native DBZUR quest engine rather than depending on FTB Quests. Its data contracts should support multiple tasks and rewards per quest, prerequisites, timers, repeatability, saga chains and server-authoritative reward delivery.
4. Implement native party/team identity before group quests and shared rewards. Keep team permission rules separate from Minecraft operator permissions.
5. Claims and server utility commands are useful support systems, but they must not delay the core DBC gameplay loop. Make each configurable and server-authoritative.
6. Use event-driven progress evaluation, bounded queues and indexed objective subscriptions. Do not poll every mission or every player each tick.
7. GeckoLib is a candidate optional integration, not a required foundation. Before adding it, prove the common/server code never loads client-only rendering classes and provide a non-Gecko fallback.
8. TerraBlender is optional and limited to biome integration use cases. It does not replace the Universe, Spaceflight, PlanetSurface or SavedData systems.
9. Treat the DMZ Super version discrepancy as unresolved metadata; test the actual uploaded JAR only as a reference, never as a pinned binary dependency.
10. Every feature is considered complete only after code, automated tests, save/reload coverage, client launch, dedicated-server launch and multiplayer validation appropriate to that feature.

## License and distribution notes

- The DragonMineZ repository identifies GPL-3.0-or-later; the uploaded DMZ Super archive also identifies GPL-family licensing. Do not copy their source or assets into the DBZUR project.
- Uploaded FTB Quests, Teams, Chunks, Essentials and Library identify All Rights Reserved terms. Use public behavior/documentation as design references only.
- ExtraQuests and ExtraLib identify MIT. Their licenses do not create a technical reason to import either library into DBZUR.
- GeckoLib identifies MIT and TerraBlender identifies LGPL-3.0-only. An optional runtime integration would need to follow its license and dependency obligations; the current core remains independent of both.
- DBC Reimagined V4 is a separate community resource pack; Modrinth metadata declares BSD-2-Clause, but the downloaded archive contained no separate license/notice file. See `docs/ASSET_CREDITS.md`. This is an explicit public-release notice gate.
- DBZUR source and its own assets retain their project terms. Third-party assets, when present, keep their own separate license and notice conditions.
