# Third-party texture notices

The actor appearance atlases include selected, adapted community textures from the following Minecraft 1.7.10 DBC resource packs. Only classic 2:1 biped atlases are adapted; incompatible UV layouts are not copied into the mod.

## Diogo92's - Dragon Block C 2.0

- Project author: Diogo_92
- License listed by Modrinth: BSD-2-Clause
- Source: https://modrinth.com/resourcepack/diogo92s-dragon-block-c
- Version: 2.0
- Pack credits: Kasai, Videl1sHere, Jin and Akira Toriyama
- Adapted examples: Goku, Goku Super Saiyan, Goku Blue, Vegeta, Vegeta GT-era variants, Piccolo, Kami and General Blue.

## Dragon Block C Reimagined V4

- Project author: @gnocchis_skins
- License listed by Modrinth: BSD-2-Clause
- Source: https://modrinth.com/resourcepack/dbc-reimagined
- Version: V4
- Adapted examples: Raditz, Goku, Android 16, Majin, Hell realm NPCs and Galactic Soldier variants.

## Adaptation

The upstream packs target Minecraft 1.7.10. This project converts only classic 64x32 biped atlases (including HD images with the same 2:1 UV layout), downsamples them to the model's 64x32 base region, mirrors the legacy right-arm and right-leg UV islands into the left-limb slots, and preserves the project's custom 128x128 accessory regions. The source archives are fetched during CI; the original archives are not bundled in the mod.

Texture choices are limited to files present in the two BSD-2-Clause-listed packs above. The separate Diogo92 Majin Addon listed as All Rights Reserved is excluded. Official JinGames Texture Pack Addon assets are also excluded because its published terms prohibit redistribution and use as a base.

The upstream pack authors retain their respective rights and license terms. This project is an independent fan-made mod and is not affiliated with or endorsed by the pack authors or JinGames.
