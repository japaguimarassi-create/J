# OriginalVerse 0.2.0 — Consolidation Roadmap

## Objective

Evolve the existing 1.20.1 Forge project into a coherent original RPG universe while preserving the current beta systems and the Claude asset catalog.

## Workstreams

### A. Visual foundation
- Preserve the 18 species, 18 hybrid pairings, four phenotype slots per pairing, 32 classes, and 24 professions from the supplied asset/catalog baseline.
- Keep all original asset paths stable where possible.
- Add an HD distribution pipeline with a machine-readable conversion manifest.
- Replace shared NPC and creature models with bespoke geo models and animation controllers.
- Add player appearance selection and server-synchronized phenotype data.

### B. Gameplay depth
- Connect species, lineage, hybrid, class, and profession data to actual attributes and unlocks.
- Expand energy disciplines into mechanically distinct systems rather than one generic energy pool.
- Add progression, mastery, training, quests, reputation, and equipment interactions.
- Build biome-aware creature spawning and natural structure generation.

### C. World systems
- Give each region a spawn ecology, structures, resources, NPC population, and progression hooks.
- Add structure templates with placement validation and configurable rarity.
- Keep admin construction commands separate from natural world generation.

### D. Quality
- Automated data validation and resource-reference checks.
- Dedicated server/client separation checks.
- Forge 1.20.1 build validation.
- Runtime smoke tests in a real client and server before marking a feature complete.

## Completion policy

A CI success means the configured build and automated checks passed. It does not prove every model, animation, combat interaction, or world-generation feature has been manually verified in Minecraft. Release notes must distinguish compiled, automated-tested, and in-game-tested features.
