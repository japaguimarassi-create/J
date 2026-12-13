# OriginalVerse — Beta 0.0.1

Minecraft Java 1.20.1 · Forge 47.4.28 recommended · Java 17.

OriginalVerse is an original fantasy/action sandbox mod built around species, lineages, hybrid ancestry, classes, professions, separate energy disciplines, talents, mutations, awakenings, equipment and world regions. Inspirations are conceptual only: this project does not depend on other gameplay mods or bundle their assets.

Beta scope: 24 registered blocks, 12 registered items, one creative tab, 18 starter species, 13 energy disciplines, 24 classes, 20 professions, 12 compatible hybrid pairs and a generated pack containing 172 PNG textures (24 blocks, 12 items and 136 character skins). The skins include 48 base-species looks, 48 hybrid looks and 40 NPC looks.

This is a technical foundation. Character creation UI, runtime hybrid genetics, combat, transformations, custom NPC entities, world generation and persistent character profiles are future milestones.

Build requirements: 64-bit JDK 17, Gradle 8.8, Python 3.11+ and Pillow. Run python -m pip install -r tools/requirements.txt, then python -m unittest discover -s tools/tests -v, then gradle build. The resource pack is generated under build/distributions.

Install the mod jar in a Forge 1.20.1 profile. The standalone resource pack is optional because matching block/item textures are packaged in the jar. NPC appearances are included as assets for future renderers; this beta does not add NPC entities yet.
