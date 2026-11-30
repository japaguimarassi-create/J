# Final integrated plan — Dragon Block Z Ultra Remake

## Goal

Build one complete, internally integrated Forge 1.20.1 mod that preserves the DBC progression loop and expands it with modern DragonMineZ-inspired combat/world systems and FTB-inspired quest, team and server-service patterns.

This plan supersedes the two initial systems plans as the forward execution roadmap. Those files remain historical records of the first progression/catalog implementation.

## Fixed constraints

- Minecraft Java 1.20.1, Forge 47.4.29, Java 17, Gradle 8.8.
- One DBZUR JAR. Only Forge is mandatory.
- Persistent growth-capable gameplay values use `long`; physics use `double`/`float`; Minecraft API-required IDs, positions and counts keep API-compatible types.
- Server-authoritative progression, combat, quests, teams, rewards, world state and permissions.
- No copied/decompiled code, binary, assets, model, sound, animation or mixin from DBC/JRMCore/DMZ/FTB or other uploaded JARs.
- Optional adapters may integrate with GeckoLib or TerraBlender when installed, but core gameplay must work without them.
- Existing data definitions are contracts and content records, not proof of an operational mechanic.

## Reference hierarchy

1. **DBC:** design identity for race/class progression, attributes, TP, training, Ki/stamina, forms, techniques, masters, missions, groups, dimensions and Dragon Balls.
2. **DragonMineZ:** Forge 1.20.1 reference for modern content organization, actors, combat entities/effects, NPCs, dimensions, structures, worldgen and travel.
3. **DMZ Super:** reference for advanced form state, mastery, maintenance and visual presentation.
4. **FTB Quests + ExtraQuests:** reference for chapter/quest/task/reward composition, timers and counter objectives.
5. **FTB Teams:** reference for parties, roles, membership and shared progression.
6. **FTB Chunks + Essentials:** reference for optional territory, homes, warps and server utility policies.
7. **GeckoLib + TerraBlender:** candidate optional technology adapters, not mandatory architecture.

See `docs/REFERENCE_MODS_AUDIT.md` for the uploaded JAR inventory, dependencies and limits of inspection.

## Execution phases

### Phase 0 — Baseline, audit and release correctness

- Reconcile README, implemented-system status, roadmap and actual build outputs.
- Keep separate status columns: exists in data, implemented in code, automated-test passed, launched in client, launched on dedicated server, multiplayer verified.
- Confirm all current JSON categories, counts, required fields, semantic ranges and cross references.
- Retain reproducible asset provenance; correct the audit artifact path; exclude original source-pack archives from uploaded artifacts.
- Preserve third-party license notices and resolve the DBC Reimagined V4 copyright-notice gap before public distribution.
- Run the full CI build and tests; manually test Minecraft client and dedicated server when those environments are available.
- Do not add another large batch of JSON until the current content is connected to gameplay.

**Exit gate:** clean CI; accurate docs; no stale counts or claims; current save/persistence behavior tested as far as the environment allows; remaining in-game gaps explicitly recorded.

### Phase 1 — DBC character and progression loop

- Complete character creation, race/class selection and appearance persistence.
- Make the six core attributes, TP, Battle Power, potential, mastery and training costs form one coherent progression economy.
- Add DBC-style training loops: targets, training challenges, weights, gravity, timed exercises and reward rules.
- Define racial baselines, class modifiers, soft caps and configurable balance curves.
- Complete Ki and stamina capacity, regeneration, cost, exhaustion and recovery states.
- Add migration/version tests and UI feedback for all mutations.

**Exit gate:** a new character can be created, trained, saved, reloaded, transferred between dimensions and synchronized without losing or duplicating progress.

### Phase 2 — Combat runtime

- Implement melee combos, hit windows, knockback and collision rules.
- Implement Ki projectiles, charged attacks, beams, discs, lasers, explosions and barriers as native entities/effects.
- Implement aim/lock-on, Ki Sense, flight, movement energy costs, dodge, block, guard break and counter windows.
- Implement beam/energy clashes with bounded server calculations and clear interruption rules.
- Connect NPC combat profiles to AI states, target selection, factions and boss phases.
- Validate damage, range, line of sight, cooldowns, resource spending and multiplayer authority.

**Exit gate:** combat works in client, dedicated server and multiplayer without client-authoritative damage or resource duplication.

### Phase 3 — Techniques, forms and masters

- Build learn/equip/upgrade flows for techniques.
- Support configurable technique parameters: kind, charge, speed, range, cost, cooldown, scaling, effect, visuals and unlock conditions.
- Add form activation, transformations, mastery, upkeep, forced deactivation, race-family compatibility and visual state.
- Add master NPCs, lessons, prerequisites, specializations and training rewards.
- Treat Ultra Instinct/Ultra Ego as high-tier forms with explicit requirements and gameplay counterplay, not only multipliers.

**Exit gate:** every enabled technique/form resolves to validated data and a complete server-side gameplay implementation.

### Phase 4 — Story, quests and NPC campaign

- Create a native quest state machine with chapters, saga chains, prerequisites, repeatability, timed missions and per-player/team progress.
- Allow multiple task records and multiple reward records per quest.
- Support event-driven objectives: defeat actor/entity, collect item, visit dimension/biome/coordinate, train attribute, learn technique, transform, craft, interact with actor and complete another quest.
- Support TP, XP, items, unlocks, titles and controlled commands as reward types.
- Add NPC dialogue, availability conditions, mission offers, escort/defend/search/fetch/boss encounters and world events.
- Make quest progress deterministic and persistent; validate all rewards on the server.

**Exit gate:** complete at least one playable saga from introduction through boss and reward, with save/reload and multiplayer tests.

### Phase 5 — Social, team and server services

- Implement party/team creation, invitations, ownership transfer, roles, permissions, privacy and friendly-fire rules.
- Support shared quest state and configurable reward distribution without duplicate claims.
- Add optional world claims and territory protection with team access rules, bounded force-load limits and admin override.
- Add configurable homes, spawn, warps, back, TPA and safe random travel.
- Add permission checks, warmups, cooldowns and cancellation on movement/damage where appropriate.
- Keep operator/admin permissions separate from team membership.

**Exit gate:** team membership and territory/service state persist; unauthorized actions are rejected; multiplayer edge cases are tested.

### Phase 6 — Dragon Balls and wishes

- Extend the existing seven-slot ledger into physical, persistent world entities and inventory items.
- Add generation/distribution, uniqueness, pickup, drop, owner/collector state and chunk-unload/reload recovery.
- Add radar with region/distance feedback and optional higher-tier tracking.
- Add transport, arrangement, summon, dragon entity/animation and wish dialogue.
- Validate every wish's requirements and effects server-side, then restart the cycle safely.
- Add Super Dragon Balls as a separate space progression layer.

**Exit gate:** seven unique spheres can be found, gathered, summoned and consumed; cycle restart survives reloads and cannot duplicate rewards.

### Phase 7 — Biology, lineage and fusion

- Implement species physiology, environmental tolerance, racial passives and exclusive abilities.
- Implement hybrid inheritance as deterministic rules over parent traits with configurable outcomes.
- Implement family trees, birth/growth stages, aging, lifespan, generation and optional natural death.
- Implement fusion types with compatibility, duration, shared control, stat combination and safe un-fusion.
- Implement Bio-Android absorption with target eligibility, interruption, cap rules and server validation.
- Integrate Zenkai, adaptation and potential without unbounded multipliers.

**Exit gate:** biology and lineage survive death/respawn, save/reload and multiplayer; fusion/absorption cannot duplicate or corrupt player state.

### Phase 8 — Universe, planets and spaceflight

- Build a persistent catalog of galaxies, star systems, stars, planets, moons, stations and discoveries.
- Use a scaled navigation layer; load detailed planetary surfaces only near active players.
- Implement planet surface dimensions, biome regions, structures, resources, gravity, atmosphere, oxygen, temperature and radiation.
- Implement ships, Spacepod-like craft, launch/landing, routes, fuel, life support and emergency return.
- Implement asteroid fields, stations, debris and controlled planetary destruction/restoration.
- Use TerraBlender only where biome-source integration materially helps; keep the universe and planet identity systems independent of it.

**Exit gate:** players can travel from a hub to a planet, land, survive local conditions, explore, return and retain discovered world state.

### Phase 9 — UI, visual polish, performance and release

- Complete HUD, character screens, technique/form menus, quest book, party UI, map/scouter and ship navigation.
- Add model rigs, animation states, particles, sounds and effects with original assets.
- Evaluate GeckoLib as an optional animation adapter only after server-safe side separation and fallback rendering exist.
- Profile entity counts, tick costs, packet rates, datapack reloads, worldgen and memory.
- Add compatibility adapters, configuration documentation, translations, changelog, crash diagnostics and release packaging.
- Keep third-party asset notices and optional-dependency disclosures in the release.

**Exit gate:** client and dedicated server start cleanly; required systems pass gameplay and performance checks; distribution includes the appropriate notices.

## Definition of done for every system

A system is not "complete" merely because a JSON record, class, command or screen exists. Its checklist is:

1. Validated content schema and cross references.
2. Implemented server-side state transitions.
3. Persistence and versioned migration tests.
4. Unit tests for boundary/invalid/duplicate cases.
5. Client presentation and network synchronization tests.
6. Dedicated-server startup and execution test.
7. Multiplayer test for authority, replay, duplication and permissions.
8. Documentation accurately reports the level of verification.

## Immediate execution order

1. Complete Phase 0 corrections and baseline checks.
2. Finish Phase 1 progression and verify real player lifecycle.
3. Deliver one complete combat loop in Phase 2.
4. Connect one complete quest/saga in Phase 4 before scaling the mission catalog.
5. Implement party/team foundations before shared quests.
6. Complete the Dragon Ball physical loop before expanding wish catalogs.
7. Build planetary travel only after the character, combat and world-state systems are stable.

This order keeps the recognizable DBC gameplay loop first, uses DMZ/FTB as systems references, and prevents a huge catalogue of inactive definitions from being mistaken for a finished game.
