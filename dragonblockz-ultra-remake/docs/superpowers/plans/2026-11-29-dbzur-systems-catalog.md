# DBZ Ultra Remake Systems and Catalog Implementation Plan

> Execution record: this plan was implemented on the isolated feature branch. Checkboxes below reflect work completed and evidence observed, not aspirations.

**Goal:** Implement the first server-authoritative player/gameplay core and a datapack-backed catalog containing 896 non-empty mechanics definitions.

**Architecture:** Preserve the Forge 1.20.1 player Capability, extend it with versioned state and safe long arithmetic, and add a JSON datapack reload catalog. Gameplay services consume immutable catalog definitions; commands provide controlled validation hooks. A versioned SimpleChannel synchronizes state.

**Tech Stack:** Java 17, Minecraft 1.20.1, Forge 47.4.29, Gradle 8.8, Gson, Brigadier, JUnit 5, GitHub Actions.

**Spec:** dragonblockz-ultra-remake/docs/superpowers/specs/2026-11-29-dbzur-systems-design.md

## Global Constraints

- Minecraft 1.20.1; Forge 47.4.29; Java 17.
- One integrated mod JAR; no mandatory gameplay addons.
- Persisted growth-capable values use long and overflow-safe math.
- Forge/Minecraft-required types remain compatible with their APIs.
- Server authority for progression, combat, resource spending, and life-cycle state.
- No copied third-party code, assets, or decompiled implementation.
- Work only on dragonblockz-ultra-remake-1.20.1; do not modify main.

## Review Focus

- Long overflow during multi-step training and formula evaluation.
- Invalid, malformed, or category-mismatched datapack definitions.
- Respawn after death versus End/dimension transfer and capability invalidation.
- Client packets arriving with malformed counts or stale protocol versions.
- Technique targets at or beyond range, creative/spectator players, cooldown boundaries, and resource insufficiency.

---

### Task 1: Long progression and character identity

- [x] Add tests for saturating multiply, progression cost, invalid inputs, and identity.
- [x] Observe the contract tests fail before implementation.
- [x] Implement methods and identity fields; preserve the nested NBT values structure for old saves.
- [x] Run full Gradle build and tests successfully.

### Task 2: Strict datapack definition catalog

- [x] Add RED tests for valid definitions, missing description, wrong category and missing category mechanics.
- [x] Implement parser, required category schemas, immutable catalog snapshots and Forge resource reload listener.
- [x] Run full build successfully with parser tests.
- [ ] Expand type/range validation to every field in each category; current validation checks required keys and selected critical types, not all semantic ranges.

### Task 3: Progression, Ki, training, forms, techniques and commands

- [x] Add and run tests for TP atomicity, progressive training cost, Ki/stamina atomicity and transformation prerequisites.
- [x] Implement training, Ki/stamina spend/regeneration, transformation requirements/upkeep and server-side technique use.
- [x] Add profile, catalog, race, train, transform, untransform, cast and permission-gated administrative TP commands.
- [x] Add race selection service with base-stat application, Ki/stamina reserves, regeneration and power recalculation.
- [x] Add Half-Saiyan compatibility with the Saiyan transformation family.
- [ ] Add dedicated unit/integration tests for technique targeting, line of sight, every cooldown boundary and command permission branches.
- [ ] Implement projectile entities, beam visuals, flight, blocking, dodging and full combat effects.

### Task 4: Life cycle, capability lifecycle and network sync

- [x] Add age-stage boundary tests and a natural-death generation reset test.
- [x] Implement versioned SimpleChannel packet registration, client-safe dispatch and sync on login, respawn, dimension change and periodic updates.
- [x] Restrict capability copy/revive/invalidate to death cloning; dimension changes do not overwrite target state.
- [x] Add configurable natural death, disabled by default; expiry resets biological age, increments generation, clears active form and refills Ki/stamina while preserving lifetime and accumulated stats.
- [x] Wire regeneration to the configured interval.
- [ ] Add packet codec/fuzz tests for wrong stat counts, invalid identifiers and stale protocol versions.
- [ ] Verify lifecycle and packets in actual singleplayer and dedicated-server sessions.

### Task 5: 896 original content definitions and catalog gate

- [x] Commit 896 populated JSON definitions with unique IDs, non-empty descriptions and category-specific parameters.
- [x] Add Gradle validateMechanicsCatalog with expected category counts and required fields.
- [x] Make Gradle check depend on the catalog validator.
- [x] Run validator; it reported 896 definitions across 12 categories.
- [x] Run full Gradle build successfully.
- [ ] Add deterministic standalone content generator. The committed JSON resources are the authoritative source of truth; generator deferred to avoid introducing a second source that could overwrite hand-reviewed data.

### Task 6: Documentation, CI and final verification

- [x] Document implemented mechanics separately from data-only categories and deferred gameplay.
- [x] Record the 896-file breakdown and one-JAR target.
- [x] Run gradle clean build --no-daemon in GitHub Actions with JDK 17.
- [x] Read final logs: BUILD SUCCESSFUL, tests passed and Validated 896 mechanics definitions across 12 categories.
- [x] Upload the mod JAR as a workflow artifact.
- [ ] Launch Minecraft client and dedicated server and test in-game behavior.
- [ ] Perform fresh independent review before merging to the default branch.

## Validation evidence

- Latest implementation commit: 84e1d93a64c79748033cddd66a204fd396003bbe
- Workflow: https://github.com/japaguimarassi-create/J/actions/runs/46274807900
- Result: success.
- Artifact: https://github.com/japaguimarassi-create/J/actions/runs/46274807900/artifacts/15315667845
- Catalog validator: 896 populated definitions across 12 categories.

## Self-review and deferred scope

This is a first vertical slice, not a complete implementation of the entire DBC feature set. Planet generation, ship entities, physical Dragon Balls/Super Dragon Balls, campaign scripting, full HUD/models/animations, NPC behavior, lineage inheritance and multiplayer playtesting remain separate milestones. No third-party DBC/JRMCore/DMZ code or assets were copied.
