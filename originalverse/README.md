# OriginalVerse — Beta 0.0.1

Minecraft Java 1.20.1 · Forge 47.4.28 recommended · Java 17.

OriginalVerse is an original fantasy/action sandbox mod built around species, lineages, hybrid ancestry, classes, professions, independent energy disciplines, talents, mutations, awakenings, equipment and world regions. Inspirations are conceptual only: no other gameplay mod is a dependency and no third-party mod assets are bundled.

## Beta 0.0.1 foundation
- 48 registered blocks and 24 registered items, shown in one creative tab.
- 18 species with four or more lineages each.
- 13 independent energy disciplines, 32 classes and 24 professions.
- 18 documented compatible hybrid pairs. Every pair has four phenotype slots: balanced, primary-dominant, secondary-dominant and rare mutation.
- A generated resource pack with 296 PNGs: 48 block textures, 24 item icons, 72 base-species skins, 72 hybrid skins and 80 NPC skins.
- Original visual families for an azure blindfolded mentor and a crimson curse regent, each with four distinct looks.
- Shared asset generation for the standalone pack and the mod jar, including English and Brazilian Portuguese item/block names.

This is a technical beta foundation. Character creation UI, persistent player profiles, runtime hybrid genetics, combat, energy resource gameplay, transformations, custom NPC entities, advanced world generation and balanced recipes remain future milestones.

## Build
Requirements: 64-bit JDK 17, Gradle 8.8, Python 3.11+ and Pillow.

Run python -m pip install -r tools/requirements.txt, then python -m unittest discover -s tools/tests -v, then gradle build.

The standalone pack is generated at build/distributions/OriginalVerse-Resource-Pack-0.0.1.zip. The mod jar is generated under build/libs.

## Install
Use a Forge 1.20.1 profile and put the generated jar in the mods folder. The external resource pack is optional; matching block, item and character texture files are embedded in the jar. NPC skins are ready-to-use art assets for future entity renderers, but beta 0.0.1 does not yet add custom NPC entities.

See BETA_STATUS.md and docs/VARIETY_AND_CONTENT_RULES.md for the scope and expansion rules.
