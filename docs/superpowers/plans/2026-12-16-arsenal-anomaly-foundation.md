# Arsenal Anomaly Foundation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Create an isolated, buildable Forge 1.20.1 mod foundation for Arsenal Anomaly, with tested injury-domain logic and stable extension points for the 12 weapons, NPCs and universal compatibility.

**Architecture:** The Forge project lives in `mods/arsenal-anomaly`, separate from the repository's existing root project. Pure Java domain classes hold injury and profile rules; Forge event handlers provide server-side integration and persistent entity storage. Weapon and adapter registries use stable namespaced IDs.

**Tech Stack:** Java 17, Minecraft 1.20.1, MinecraftForge 47.4.x, ForgeGradle 6.x, Gradle 8.8, dependency-free Java assertion tests, GitHub Actions.

**Spec:** `docs/superpowers/specs/2026-12-16-arsenal-anomaly-first-implementation-design.md`

## Global Constraints

- Use Minecraft Java 1.20.1, Forge and Java 17.
- Keep the mod isolated at `mods/arsenal-anomaly`.
- Keep all gameplay authority on the logical server.
- Do not add world structures, biomes or world generation.
- Do not make the core depend on JJK, Dragon Ball or other optional mods.
- Unknown/non-humanoid anatomy must use generic impact handling.
- Do not create duplicate Ki, cursed-energy or other external resource meters.
- Do not modify the repository's `main` branch.

## Review Focus

- Client-side class loading on a dedicated server: the mod must load without referencing client-only classes from common initialization.
- Duplicate damage/death events: injury processing must not apply the same wound twice for one event.
- Entity persistence: namespaced data must survive save/load without replacing unrelated persistent tags.
- Unknown or non-humanoid targets: no inferred human critical zones.
- Blood/bleeding edge cases: blood remains within 0–100 and bleeding never increases blood or creates negative values.

---

### Task 1: Isolated Forge workspace and mod entry point

**Files:**
- Create: `mods/arsenal-anomaly/settings.gradle`
- Create: `mods/arsenal-anomaly/build.gradle`
- Create: `mods/arsenal-anomaly/gradle.properties`
- Create: `mods/arsenal-anomaly/src/main/java/com/japaguimarassi/arsenalanomaly/ArsenalAnomaly.java`
- Create: `mods/arsenal-anomaly/src/main/resources/META-INF/mods.toml`
- Create: `mods/arsenal-anomaly/src/main/resources/pack.mcmeta`
- Create: `mods/arsenal-anomaly/.gitignore`
- Create: `.github/workflows/arsenal-anomaly-build.yml`

**Interfaces:**
- Produces mod ID `arsenalanomaly`, package `com.japaguimarassi.arsenalanomaly`, and a Forge entry point named `ArsenalAnomaly`.

- [ ] Create the Gradle workspace pinned to Minecraft 1.20.1, Forge 47.4.x, Java 17 and official mappings.
- [ ] Create Forge metadata with the exact mod ID and matching dependency ranges.
- [ ] Create the main mod class and register the mod items, explicit entity profiles and lifecycle logging.
- [ ] Add CI that runs the isolated project's Gradle build on pushes and pull requests.
- [ ] Verify build using `gradle build` or CI; record the actual result.

### Task 2: Pure injury domain model and tests

**Files:**
- Create: `src/main/java/com/japaguimarassi/arsenalanomaly/injury/BodyRegion.java`
- Create: `src/main/java/com/japaguimarassi/arsenalanomaly/injury/WoundSeverity.java`
- Create: `src/main/java/com/japaguimarassi/arsenalanomaly/injury/ConsciousnessState.java`
- Create: `src/main/java/com/japaguimarassi/arsenalanomaly/injury/InjurySnapshot.java`
- Create: `src/main/java/com/japaguimarassi/arsenalanomaly/injury/InjuryRules.java`
- Test: `src/test/java/com/japaguimarassi/arsenalanomaly/injury/InjuryRulesTest.java`

**Interfaces:**
- `InjurySnapshot(double blood, double bleedingPerSecond, double shock, ConsciousnessState consciousness)`
- `InjuryRules.applyWound(InjurySnapshot state, BodyRegion region, WoundSeverity severity)`
- `InjuryRules.tick(InjurySnapshot state, double seconds)`
- `InjuryRules.resolveRegion(double normalizedHeight, boolean hasHumanoidAnatomy)`

- [ ] Write tests for blood clamping, non-negative bleeding, generic fallback and critical-region classification.
- [ ] Run tests and confirm they fail because the domain types/rules are absent.
- [ ] Implement immutable domain types and pure deterministic rules.
- [ ] Run focused tests and the complete test suite; confirm all pass.

### Task 3: Entity profile and persistent injury state

**Files:**
- Create: `src/main/java/com/japaguimarassi/arsenalanomaly/profile/EntityProfile.java`
- Create: `src/main/java/com/japaguimarassi/arsenalanomaly/profile/EntityProfileProvider.java`
- Create: `src/main/java/com/japaguimarassi/arsenalanomaly/profile/ProfileRegistry.java`
- Create: `src/main/java/com/japaguimarassi/arsenalanomaly/injury/InjuryStorage.java`
- Create: `src/main/java/com/japaguimarassi/arsenalanomaly/injury/InjuryEvents.java`

**Interfaces:**
- `EntityProfileProvider#getProfile(LivingEntity entity)`
- `InjuryStorage#read(LivingEntity entity)`
- `InjuryStorage#write(LivingEntity entity, InjurySnapshot snapshot)`

- [ ] Test profile fallback selection and ensure unknown entities are non-humanoid by default.
- [ ] Implement profile provider resolution and namespaced persistent data storage.
- [ ] Register server-side living-entity tick handling and advance injury state.
- [ ] Verify dedicated-server-safe imports and compile.

### Task 4: Weapon definition registry for all 12 archetypes

**Files:**
- Create: `src/main/java/com/japaguimarassi/arsenalanomaly/weapon/WeaponId.java`
- Create: `src/main/java/com/japaguimarassi/arsenalanomaly/weapon/WeaponSpec.java`
- Create: `src/main/java/com/japaguimarassi/arsenalanomaly/weapon/WeaponCatalog.java`
- Test: `src/test/java/com/japaguimarassi/arsenalanomaly/weapon/WeaponCatalogTest.java`

**Interfaces:**
- `WeaponSpec(WeaponId id, String registryName, int magazineSize, double damage, double range, int cooldownTicks, AmmoType ammunitionType)`
- `WeaponCatalog.all()`
- `WeaponCatalog.byId(WeaponId id)`

- [ ] Write tests that assert exactly 12 unique archetypes, valid magazine sizes, positive range and unique registry names.
- [ ] Run tests and verify expected failure before implementation.
- [ ] Implement the immutable catalog with fictional, Minecraft-balanced values.
- [ ] Run all tests and verify the catalog contains exactly 12 entries.

### Task 5: Documentation and release boundary

**Files:**
- Create: `mods/arsenal-anomaly/README.md`
- Modify: `docs/RESEARCH_AND_ARCHITECTURE.md`
- Modify: `docs/UNIVERSAL_COMPATIBILITY.md`

- [ ] Document build steps, supported baseline, implemented features and known limitations.
- [ ] Update project status to distinguish implemented foundation from planned features.
- [ ] Verify the diff contains no changes to `main` and no copied third-party assets.

## Verification commands

Run from `mods/arsenal-anomaly`:

- `gradle test`
- `gradle build`

The CI workflow runs `gradle clean test build` and uploads the resulting JAR as a workflow artifact. Core assertions are executed by the dependency-free `CoreVerification` runner from the Gradle test lifecycle. A build is only marked verified after the workflow result is observed.
