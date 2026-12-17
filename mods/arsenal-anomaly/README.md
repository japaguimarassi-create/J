# Arsenal Anomaly

A Minecraft Java 1.20.1 Forge mod built as an isolated project inside the repository.

## Development baseline

- Minecraft: 1.20.1
- Forge: 47.4.26
- Java: 17
- Mod ID: `arsenalanomaly`

## Build

From this directory, with JDK 17 and Gradle 8.8 installed:

```bash
gradle clean test build
```

The distributable JAR is written to `build/libs/`. GitHub Actions runs the same build and publishes the JAR as a workflow artifact.

## Implemented in the current foundation

- Forge mod entry point and metadata.
- Twelve registered firearm items with separate fictional gameplay definitions.
- Four ammunition categories.
- Magazine state, manual reload and server-side hitscan damage.
- Injury state model with blood reserve, bleeding, shock and consciousness.
- Server-side injury persistence on living entities.
- Safe generic fallback for entities without an explicit anatomy profile.
- Neutral entity profile contract and registry foundation.
- Dependency-free core assertions executed by the Gradle test lifecycle.

## Not implemented yet

- Original 3D weapon models, item textures, animations and dedicated sound assets.
- Region-accurate hitboxes and per-body-part wounds.
- Full player immobilization, stabilization, rescue and safe-bed recovery.
- Bandit and Police entities and their AI.
- JJK and Dragon Ball native adapters.
- Canonical or generated vengeance entities.
- Datapack-driven profile loading and full adapter discovery.

The current weapon items use a simple hitscan interaction and generic injury events. They are functional gameplay foundations, not final presentation or balance.
