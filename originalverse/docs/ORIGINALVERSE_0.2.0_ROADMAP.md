# OriginalVerse — Roadmap after 0.3.0

## Objective

Evolve the existing Minecraft Java Edition 1.20.1 Forge project into a coherent original RPG universe while preserving the Claude asset catalog and the previous gameplay baseline.

## Implemented in this milestone

- GeckoLib 4.8.6 Forge dependency declared in Gradle and mods.toml.
- NPC and creature entities converted to GeckoLib GeoEntity.
- GeckoLib entity renderers replace the old shared vanilla renderers.
- Twenty-four creature-archetype and twenty NPC-archetype geometry files, each with deterministic silhouette details generated from original family/role templates.
- Idle, walk, attack, hurt, special, and NPC wave animation resources.
- Geometry/animation export integrated into both mod JAR resources and resource-pack ZIP generation.
- HD resource pack scales textures and corresponding model UV coordinates together.
- Nine Forge biome modifiers add biome-specific natural creature spawns; a server-side spawn director selects creature archetypes by biome.
- Four single-piece Jigsaw structures have generated NBT templates, template pools and random-spread StructureSets.

## Remaining workstreams

### A. Visual fidelity
- Preserve the 18 species, 18 hybrid pairings, four phenotype slots per pairing, 32 classes, and 24 professions from the supplied asset/catalog baseline.
- Refine the 44 archetype-specific generated models into individually hand-authored Blockbench rigs, UV layouts and animation sets; add model-specific attachments, facial anatomy, and further silhouette refinement.
- Implement the phenotype-aware player renderer so species, lineages and hybrid phenotypes appear on the actual player.
- Add layered armor, hair, horns, tails, wings, accessories and held equipment.

### B. Gameplay depth
- Connect species, lineage, hybrid, class, and profession data to actual attributes and unlocks.
- Expand energy disciplines into mechanically distinct systems rather than one generic energy pool.
- Add progression, mastery, training, quests, reputation, and equipment interactions.
- Expand the current single-piece Jigsaw sites into multi-piece modular structures and regional dungeons.

### C. World systems
- Give each region a deeper spawn ecology, structures, resources, NPC population, and progression hooks; the current 0.3.0 ecology uses selected vanilla biomes rather than custom biome generation.
- Add more structure templates, multi-piece jigsaw connections, placement validation, biome-specific rarity and structure-aware NPC populations.
- Keep admin construction commands separate from natural world generation.

- Implement water navigation and water spawn placement for aquatic archetypes before enabling their natural spawns.

### D. Quality
- Automated data validation and resource-reference checks.
- Dedicated server/client separation checks.
- Forge 1.20.1 build validation.
- Runtime smoke tests in a real client and server before marking a feature complete.

## Completion policy

A CI success means the configured build and automated checks passed. It does not prove every model, animation, combat interaction, or world-generation feature has been manually verified in Minecraft. Release notes must distinguish compiled, automated-tested, and in-game-tested features.


## 0.3.0 delivery notes

The 0.3.0 branch introduces natural surface spawning for selected creature archetypes and four single-piece Jigsaw structures. These features are automated-test/build candidates but still require visual and gameplay smoke testing in newly generated worlds. The aquatic archetypes, multi-piece structure chains, and custom biome generation remain future work.
