# OriginalVerse — Beta 0.0.1

Minecraft Java 1.20.1 · Forge 47.4.28 recommended · Java 17.

OriginalVerse is an original fantasy/action sandbox mod built around species, lineages, hybrid ancestry, classes, professions, independent energy disciplines, talents, mutations, awakenings, equipment and world regions. Inspirations are conceptual only: no other gameplay mod is a dependency and no third-party mod assets are bundled.

## Beta 0.0.1 foundation
- 48 registered blocks and 24 registered items, with a dedicated creative tab.
- 18 species and lineage definitions.
- 13 independent energy disciplines, 32 classes and 24 professions.
- 18 compatible hybrid pairs, each with four phenotype slots.
- 296 generated PNGs: 48 block textures, 24 item icons, 72 base-species skins, 72 hybrid skins and 80 NPC skins.
- Expanded design catalogs: 24 talents, 20 mutations, 16 awakenings, 24 creature archetypes, 18 world regions, 20 equipment families and 18 combat styles.
- English and Brazilian Portuguese names; a shared asset generator keeps the standalone pack and mod assets aligned.

This is a technical beta foundation. Character creation UI, persistent player profiles, runtime hybrid genetics, combat, energy-resource gameplay, transformations, custom NPC entities, advanced world generation and fully balanced recipes remain future milestones. The expansion catalogs are authored data contracts; not all are loaded into runtime gameplay in this beta.

## Build
Requirements: 64-bit JDK 17, Gradle 8.8, Python 3.11+ and Pillow.

Run python -m pip install -r tools/requirements.txt, then python -m unittest discover -s tools/tests -v, then gradle build.

The standalone pack is generated at build/distributions/OriginalVerse-Resource-Pack-0.0.1.zip. The mod jar is generated under build/libs.

## Install
Use a Forge 1.20.1 profile and put the generated jar in the mods folder. The external resource pack is optional because matching block, item and player textures are embedded in the jar. NPC skins are included for future entity renderers; beta 0.0.1 does not yet add custom NPC entities.

See BETA_STATUS.md, docs/VARIETY_AND_CONTENT_RULES.md and data/catalogs/EXPANSION_GUIDE.md for expansion rules and content boundaries.
