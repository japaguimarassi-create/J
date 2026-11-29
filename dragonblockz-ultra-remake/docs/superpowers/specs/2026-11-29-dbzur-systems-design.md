# Dragon Block Z Ultra Remake — Systems and Data Catalog Design

## Intent

Expand the existing Forge 1.20.1 foundation into the first integrated gameplay core: a persistent character profile, safe long-based progression, race/form/technique definitions loaded from datapacks, server-authoritative training and Ki costs, life-cycle tracking, and a reproducible catalog of more than 800 content definitions. This advances the all-in-one mod without pretending that the entire universe, HUD, models, or story campaign are already complete.

## Goals

- Preserve Minecraft Java 1.20.1, Forge 47.4.29, Java 17, and one required mod JAR.
- Keep growth-capable persistent quantities as long and use overflow-safe arithmetic.
- Persist race, class, active form, progression, Ki, stamina, and age data.
- Load and validate data-driven mechanics during resource reload.
- Implement server-authoritative character selection, training, transformation activation, technique use, Ki/stamina regeneration, and age progression.
- Publish 896 non-empty JSON definitions across 12 categories, each carrying category-specific mechanics.
- Synchronize player progression to clients and correctly handle death versus dimension cloning.
- Validate data and code in GitHub Actions.

## Non-goals for this milestone

- Claiming the complete DBC/DMZ feature set is finished.
- A literal port, decompilation, or reuse of third-party DBC/JRMCore/DMZ code or assets.
- Shipping copied Dragon Ball models, textures, sounds, animations, or artwork.
- Full planet-dimension world generation, navigation UI, ship entities, Dragon Ball physical entities, campaign scripting, custom player models, and final HUD rendering. Their catalog contracts and roadmap entries can be prepared, but they remain separate implementation milestones.
- Making external mods mandatory.

## Constraints

- Minecraft 1.20.1; Forge 47.4.29; Java 17.
- One integrated mod/JAR; no mandatory gameplay addons.
- Long-lived progression values use long, NBT putLong/getLong, and network writeLong/readLong.
- Minecraft-required coordinates, registry indices, slots, and API types retain their required types.
- Server is authoritative; clients send requests and never dictate final damage, Ki, TP, age, or unlock state.
- Data definitions are independent original content. No third-party code or assets are incorporated.
- The existing feature branch is the isolated work target; the default branch remains untouched.

## Approaches considered

1. **Hard-coded Java registries.** Straightforward to compile and type-check, but every balance/content edit requires a code rebuild and hundreds of definitions become difficult to maintain.
2. **Datapack-backed mechanic catalog.** A reload listener parses JSON definitions into immutable typed snapshots; gameplay services query that catalog. Chosen because Forge 1.20.1 supports resource reload listeners and datapack resources, and because it lets the 896 entries remain data rather than redundant classes.
3. **Directly depend on or port existing DBC/DMZ implementations.** Rejected because it would introduce dependencies the user explicitly does not want and would cross documented license/IP boundaries without permission.

## Architecture

### Player state

Keep the existing player Capability as the persistent source of truth. Extend its schema with identity fields and the needed long stats. Copy only the death-respawn case from the original player; do not copy/replace data on dimension transfer. Synchronize with a versioned SimpleChannel packet on login, respawn, and dimension change, and after server-side mutations.

### Mechanics data

Place definitions under `src/main/resources/data/dbzur/dbzur/<category>/<id>.json`. A single Forge `SimpleJsonResourceReloadListener` groups definitions by category and publishes an immutable snapshot. Invalid schemas, mismatched categories, duplicate IDs, empty descriptions, or missing category-specific fields fail reload with actionable errors.

Categories and counts:

| Category | Files | Purpose |
|---|---:|---|
| races | 24 | Physiology, life span, base attributes, Ki and stamina |
| classes | 24 | Combat/training roles and modifiers |
| forms | 128 | Unlock requirements, multipliers, upkeep, race compatibility |
| techniques | 256 | Ki/stamina cost, cooldown, range, scaling, effects |
| planets | 64 | Gravity, atmosphere, temperature, radiation and resources |
| missions | 128 | Objectives, requirements, target counts and rewards |
| masters | 64 | Teaching discipline, lessons and eligibility |
| traits | 64 | Biological/passive triggers and modifiers |
| wishes | 32 | Dragon wish costs, requirements and effects |
| life_stages | 16 | Growth stages, age bounds and modifiers |
| recipes | 64 | Input/output and crafting conditions |
| events | 32 | World triggers, duration and reward/difficulty profiles |
| **Total** | **896** | Non-empty, uniquely identified definitions |

### Gameplay services

Keep command handling, persistence, and gameplay rules separate. Training computes cost using saturating arithmetic and charges TP only after all checks pass. Transformation activation validates catalog membership, race family, power, and mastery. Technique use validates requirements and range before spending resources, applies damage only on the server, and enforces per-player cooldowns. Ki and stamina regeneration run on controlled server ticks. Age tracks both biological age and lifetime, with natural death disabled by default and configurable.

### Validation

- JUnit tests cover long arithmetic, definition parsing, category validation, training costs, Ki spending, and transformation requirements.
- A Gradle catalog-validation task checks all 896 JSON files, required keys, non-empty descriptions, unique category IDs, and expected per-category counts.
- GitHub Actions runs `gradle clean build --no-daemon` and uploads the JAR only on success.
- Build success proves compilation and automated tests only; client and dedicated-server launch tests remain explicitly separate.

## Success criteria

This milestone is successful only when the CI build and automated tests pass, the catalog validator confirms 896 valid definitions, player state is versioned and synchronized, and the README/roadmap accurately distinguish implemented mechanics from deferred world/content systems.
