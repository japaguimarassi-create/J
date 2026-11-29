# DBZ Ultra Remake Systems and Catalog Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox syntax for tracking.

**Goal:** Implement the first server-authoritative player/gameplay core and a datapack-backed catalog containing 896 non-empty mechanics definitions.

**Architecture:** Preserve the Forge 1.20.1 player Capability, extend it with versioned state and safe long arithmetic, and add a JSON datapack reload catalog. Gameplay services consume immutable catalog definitions; commands provide controlled validation hooks. A versioned SimpleChannel synchronizes state.

**Tech Stack:** Java 17, Minecraft 1.20.1, Forge 47.4.29, Gradle 8.8, Gson, Brigadier, JUnit 5, GitHub Actions.

**Spec:** `dragonblockz-ultra-remake/docs/superpowers/specs/2026-11-29-dbzur-systems-design.md`

## Global Constraints

- Minecraft 1.20.1; Forge 47.4.29; Java 17.
- One integrated mod JAR; no mandatory gameplay addons.
- Persisted growth-capable values use long and overflow-safe math.
- Forge/Minecraft-required types remain compatible with their APIs.
- Server authority for progression, combat, resource spending, and life-cycle state.
- No copied third-party code, assets, or decompiled implementation.
- Work only on `dragonblockz-ultra-remake-1.20.1`; do not modify `main`.

## Review Focus

- Long overflow during multi-step training and formula evaluation.
- Invalid, malformed, or category-mismatched datapack definitions.
- Respawn after death versus End/dimension transfer and capability invalidation.
- Client packets arriving with malformed counts or stale protocol versions.
- Technique targets at or beyond range, creative/spectator players, cooldown boundaries, and resource insufficiency.

---

### Task 1: Long progression and character identity

**Files:**
- Modify: `src/main/java/br/com/japa/dbzur/core/progression/LongStat.java`
- Modify: `src/main/java/br/com/japa/dbzur/core/progression/LongValueMath.java`
- Modify: `src/main/java/br/com/japa/dbzur/core/progression/ICharacterProgression.java`
- Modify: `src/main/java/br/com/japa/dbzur/core/progression/CharacterProgression.java`
- Test: `src/test/java/br/com/japa/dbzur/core/progression/LongValueMathTest.java`
- Test: `src/test/java/br/com/japa/dbzur/core/progression/CharacterProgressionTest.java`

**Interfaces:**
- Produces: `LongValueMath.saturatingMultiply(long,long,long,long)`; `LongValueMath.progressionCost(long,long,long,long)`; identity getters/setters for race, class, and active form.
- All persistent numeric player state remains indexed by `LongStat`.

- [ ] Add tests for saturating multiply, triangular cost, invalid inputs, and identity defaults.
- [ ] Run `gradle test --no-daemon`; expected RED because the new methods/accessors are absent.
- [ ] Implement only the tested methods and fields; preserve the old NBT schema when loading.
- [ ] Run `gradle clean build --no-daemon`; expected GREEN.

### Task 2: Strict datapack definition catalog

**Files:**
- Create: `core/content/MechanicDefinition.java`
- Create: `core/content/MechanicDefinitionValidator.java`
- Create: `core/content/MechanicsCatalog.java`
- Create: `core/content/MechanicsReloadListener.java`
- Create: `core/content/ContentReloadEvents.java`
- Modify: `DragonBlockZUltraRemake.java`
- Test: `core/content/MechanicDefinitionValidatorTest.java`

**Interfaces:**
- `MechanicDefinition.parse(String, ResourceLocation, JsonObject)`
- `MechanicDefinition.longValue(String,long)`, `doubleValue(String,double)`, `stringValue(String,String)`
- `MechanicsCatalog.find(String,ResourceLocation)`, `all(String)`, `count(String)`, `replaceAll(...)`

- [ ] Add RED tests for valid definitions, missing schema/name/description/parameters, wrong category, and missing category-specific keys.
- [ ] Run focused JUnit tests; expected RED for missing catalog classes.
- [ ] Implement parser, category schemas, immutable catalog snapshots, and Forge reload registration.
- [ ] Run full build; expected GREEN.

### Task 3: Progression, Ki, training, forms, and techniques

**Files:**
- Create: `core/progression/TrainingService.java`
- Create: `core/ki/KiService.java`
- Create: `core/forms/TransformationService.java`
- Create: `core/techniques/TechniqueService.java`
- Create: `core/commands/DBZURCommands.java`
- Test: service tests under matching `src/test/java/br/com/japa/dbzur` packages.

**Interfaces:**
- Training consumes `ICharacterProgression`, a `LongStat`, and a positive unit count; it returns a structured success/failure result and never charges TP on failure.
- Ki/stamina spending returns false without mutating either value if either resource is insufficient.
- Form activation validates catalog entry, race family, power, and mastery before writing active form.
- Technique execution validates server-side target/range, requirements, resources, and cooldown before spending or dealing damage.

- [ ] Add tests for failed purchases, cost overflow, invalid target/range contracts, resource atomicity, and form prerequisites.
- [ ] Verify RED before production changes.
- [ ] Implement services with all world mutation on the server thread.
- [ ] Register self-service profile/race/train/form/technique commands and permission-gated administrative TP grants.
- [ ] Run full build; expected GREEN.

### Task 4: Life cycle, capability lifecycle, and network sync

**Files:**
- Create: `core/life/LifeCycleService.java`
- Create: `network/DBZURNetwork.java`
- Create: `network/ProgressionSyncPacket.java`
- Create: `network/ClientPacketHandler.java`
- Modify: `core/progression/ProgressionEvents.java`
- Modify: `DragonBlockZUltraRemake.java`
- Test: pure life-stage and packet codec tests where feasible.

**Interfaces:**
- Player capability sync serializes every `LongStat` as long plus race/class/form identifiers.
- Client handler only applies data to the local player capability.
- Death clone copies the original capability; dimension clone does not overwrite target state.
- Natural death config is disabled by default.

- [ ] Add tests for age-stage boundaries and packet field-count/version rules.
- [ ] Verify RED for uncovered methods.
- [ ] Implement packet registration, client-safe dispatch, login/respawn/dimension synchronization, and server tick services.
- [ ] Correctly revive/invalidate old capabilities only in the death clone path.
- [ ] Run full build; expected GREEN.

### Task 5: 896 original content definitions and catalog gate

**Files:**
- Create: 896 JSON files in `src/main/resources/data/dbzur/dbzur/<category>/` as enumerated in the design spec.
- Create: `tools/generate_mechanics_catalog.py`
- Modify: `build.gradle`
- Test: `tools/validate_mechanics_catalog.py` or the Gradle validation task.

- [ ] Generate category-specific definitions with unique IDs, non-empty descriptions, and complete mechanic parameters.
- [ ] Add Gradle task `validateMechanicsCatalog` to verify all 896 JSON resources and expected category counts.
- [ ] Make `check` depend on the catalog validator.
- [ ] Run the validator; expected 896 valid files across 12 categories.
- [ ] Run full build; expected GREEN.

### Task 6: Documentation, CI, and final verification

**Files:**
- Modify: `README.md`
- Modify: `docs/ARCHITECTURE.md`
- Modify: `docs/ROADMAP.md`
- Create: `docs/IMPLEMENTED_SYSTEMS.md`
- Modify if needed: `.github/workflows/dbzur-build.yml`

- [ ] Mark only the mechanics proven by code/tests as implemented.
- [ ] Identify data-only catalogs separately from connected gameplay and deferred world/UI systems.
- [ ] Run `gradle clean build --no-daemon` in GitHub Actions.
- [ ] Read full workflow conclusion and logs; publish the artifact only if the workflow succeeds.
- [ ] Report exact file count, category count, commit, workflow status, and remaining in-game validation.

## Self-review

Coverage maps to the spec as follows: persistent player state and overflow-safe math (Task 1); data-driven categories and strict schema (Task 2); training/Ki/forms/techniques/commands (Task 3); lifecycle and networking (Task 4); all 896 category files and build-time validation (Task 5); documentation and CI claims (Task 6). Planet generation, ship entities, physical Dragon Balls, campaign scripting, final HUD/models, and multiplayer playtesting remain explicitly deferred by the design spec.
