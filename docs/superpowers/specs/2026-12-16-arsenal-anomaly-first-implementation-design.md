# Arsenal Anomaly — First Executable Milestone Design

## Intent

Turn the existing planning-only branch into a separately buildable Minecraft Forge mod without disturbing the repository's existing project. The first milestone must produce a real, loadable mod and a tested gameplay foundation that later weapon, NPC and compatibility work can extend.

## Confirmed project requirements

- Minecraft Java 1.20.1, Forge, Java 17 as the provisional project baseline already recorded in the research document.
- Exactly 12 initial firearm archetypes.
- Body-region injury state, bleeding, incapacitation and recovery are core systems.
- The first human NPC archetypes are Bandit and Police.
- External mods retain authority over their species, custom energy, defenses, transformations, regeneration and death rules.
- No new structures, biomes or world-generation content.
- All gameplay decisions that affect the world are server-authoritative.
- The existing `main` branch must remain untouched.

## Approaches considered

1. **Add Forge files at repository root.** Rejected because the repository's default project is unrelated and root-level Gradle files could collide with it.
2. **Create an isolated Forge subproject at `mods/arsenal-anomaly`.** Selected. It keeps the existing repository intact, provides a conventional Forge workspace, and allows CI to build only this mod.
3. **Start with a data-only prototype and defer the loader project.** Rejected because it would not prove the mod can load in Minecraft or provide a usable foundation.

## Selected design

Create a self-contained Forge 1.20.1 project under `mods/arsenal-anomaly`, using Java 17 and Forge 47.4.x. Keep the core dependency-free beyond Forge for the first milestone; do not add GeckoLib or third-party hitbox libraries until original models and verified compatibility needs exist.

The first executable slice will include:
- Forge entry point, metadata, Gradle build and automated build workflow.
- A stable mod ID, namespaced configuration and server-side event registration.
- A pure-Java injury domain model with named body regions, wound severity, blood reserve, bleeding and consciousness states.
- Entity-persistent injury storage that does not assume all living entities are human.
- A conservative hit-region resolver. Unmapped/non-humanoid entities use a generic region; the core never guesses heart/neck anatomy.
- A server tick service that advances bleeding and transitions an entity to an incapacitated state at configured thresholds.
- A recovery contract and safe-location validation; actual player relocation is a later slice after the state machine is tested.
- A weapon registry for the 12 specified archetypes, with fictional gameplay stats. Full firing, reload, ammunition and assets will be built as a subsequent isolated feature slice.
- A neutral entity-profile API boundary and optional-adapter registration contract. No hard dependency on JJK, Dragon Ball or any other mod.
- Unit tests for pure logic and a GitHub Actions build check.

## Non-goals for this milestone

- No new world structures, cities, vehicles, biomes or world generation.
- No copied third-party models, textures, skins, sounds or code.
- No unsupported automatic discovery of undocumented energy systems.
- No conversion of unrelated species into curses or other franchise-specific entities.
- No claims that the 12 weapons, NPCs, full hitbox anatomy, visual assets or external adapters are finished until each is implemented and verified.

## Implementation calls

- Use `mods/arsenal-anomaly` as the isolated project root.
- Use Java 17, official Mojang mappings, Minecraft 1.20.1 and Forge 47.4.x.
- Use server-side persistent entity data for the initial injury prototype; expose a stable profile interface so a later capability/API layer can replace storage without rewriting gameplay rules.
- Keep pure rules in classes that can be unit-tested without launching Minecraft.
- Start with generic injury behavior and opt-in profile metadata. JJK and Dragon Ball adapters are separate later modules.
- Commit only to `mod/arsenal-anomaly-foundation`.

## Acceptance criteria

1. The isolated Gradle project resolves and compiles against the selected Forge version.
2. Forge metadata loads the mod under the ID `arsenalanomaly`.
3. The pure injury model has automated tests for region fallback, bleeding bounds, critical thresholds, and incapacitation transitions.
4. Server-side entity state is namespaced and does not overwrite unrelated persistent data.
5. The 12 weapon archetypes are represented by stable registry identifiers and documented fictional gameplay definitions.
6. CI builds the isolated mod and reports the artifact path.
7. No files on `main` are modified.
