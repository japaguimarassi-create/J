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
- Original pixel-art item icons and English/Brazilian Portuguese names.
- Four ammunition categories, available in the Combat creative tab and craftable through four recipes.
- Magazine state, manual reload and server-side hitscan damage.
- Injury state model with blood reserve, bleeding, shock and consciousness.
- Downed-state movement restrictions and combat/item-use lockout while incapacitated.
- Configurable bed recovery that stabilizes bleeding, clears shock and restores consciousness.
- Two registered human faction NPCs: Bandit and Police, with faction-aware hostile targeting and spawn eggs.
- Server-side injury persistence on living entities.
- Explicit blood-bearing profiles for selected vanilla humanoids.
- Safe generic fallback for unknown entities and entities without blood support.
- Height-based hit-region mapping for supported humanoids; critical anatomy is never guessed from an unknown model.
- Neutral entity profile contract and registry foundation.
- Dependency-free core assertions executed by the Gradle test lifecycle.
- Server-authoritative injury updates for explicitly registered blood-bearing profiles.

## Not implemented yet

- Original 3D weapon models, first-person arms, reload animations and dedicated sound assets.
- Full anatomical hitboxes for each body region.
- NPC rescue and transport to safe recovery points; current bed recovery is player-initiated.
- Dedicated faction uniforms, custom skins and ranged police equipment; current NPCs use generic player-model skins and melee combat.
- JJK and Dragon Ball native adapters.
- Canonical or generated vengeance entities.
- Datapack-driven profile loading and full adapter discovery.

The current firearm items use a simple hitscan interaction and generic injury events. They are a playable foundation, not the final weapon presentation or balance.
