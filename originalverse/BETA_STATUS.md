# Beta 0.0.1 status

## Implemented and validated in source

- Forge 1.20.1 project, 48 registered blocks, 24 registered items and a dedicated creative tab.
- 18 species definitions with four lineage slots each; 13 energy disciplines.
- 32 classes and 24 professions, kept independent from species and ancestry.
- 18 approved hybrid pairs with four phenotype variants each.
- Persistent player profile stored in Forge player NBT and copied on player replacement.
- Commands for species selection, hybrid ancestry, class, profession, profile inspection and clearing.
- Server-side validation of IDs, lineage slots, hybrid compatibility and phenotype IDs.
- Attribute preview for pure and hybrid ancestry.
- Runtime JSON catalogs embedded by the resource generator, with startup consistency checks.
- 296 deterministic PNG assets and automated resource/catalog contract tests.

## Explicitly not implemented yet

- Automatic player-skin rendering or client-side profile synchronization.
- Applying profile attributes to health, movement, damage, energy or combat.
- Energy-resource gameplay, techniques, combat styles as active combat logic, skill trees or transformations.
- Quests/reputation, custom NPC entity AI, advanced world generation, recipe/balance pass, animated models or custom 3D geometry.

The expansion catalogs are authored data; they are not claims that every entry is already active in gameplay. CI success verifies source tests, Forge compilation and packaging. It does not prove in-game balance, multiplayer presentation or a complete gameplay loop.

## Next runtime milestones

1. Client profile synchronization and custom player renderer that applies the selected base/hybrid skin.
2. Attributes connected to actual entity attributes and energy progression.
3. Class/profession progression and gameplay hooks, independently balanced.
4. Save-data migration/versioning, character creation UI and server configuration.
