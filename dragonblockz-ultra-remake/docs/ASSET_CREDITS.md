# Visual asset credits and adaptation notes

## DBC Reimagined V4

- Project: Dragon Block C Reimagined
- Release used: V4
- Source page: https://modrinth.com/resourcepack/dbc-reimagined/version/V4
- Project page: https://modrinth.com/resourcepack/dbc-reimagined
- Creator contact published on the project page: @gnocchis_skins
- License declared by Modrinth project metadata: BSD-2-Clause
- Original target: Dragon Block C for Minecraft 1.7.10

The downloaded V4 archive did not contain a standalone LICENSE, NOTICE, or credits file. The BSD-2-Clause designation is therefore recorded from the Modrinth project metadata, not from a license file inside the archive. The source project page and creator attribution are retained here and in PNG metadata. Keep this notice with any redistributed derivative assets.

## Adaptation performed in DBZ Ultra Remake

Selected NPC and race texture maps from the DBC Reimagined V4 resource pack are adapted for this independent Minecraft 1.20.1 Forge project. The import tool normalizes legacy 128x64 and 64x32 UV layouts, converts player race maps to modern 64x64 skins, preserves existing left-arm and left-leg maps where the source supplies them, and mirrors the classic limbs where it does not.

The actor atlas retains the source character map in the original UV-compatible upper area. Additional texture regions are reserved for this project's own horns, antennae, ears, scouters, armor details, wings, boots, cape, tail, and halo geometry. Era variants receive only subtle color grading to avoid washing out the source artwork.

The face-choice overlays and hair-shading texture are project-generated, not copied from DBC Reimagined. No DBC or JRMCore code, binaries, sounds, or models are included.

## Scope and limitations

DBC Reimagined V4 targets Minecraft 1.7.10. Its source UV maps are not plug-and-play in 1.20.1. The import process adapts texture layout and this project's renderer UV offsets; it does not copy DBC's original model or guarantee visual correctness in-game. A real Forge client visual check is still required before calling the migration fully validated.

The separate Diogo92's - Dragon Block C pack was inspected but not used. Its Modrinth page declares BSD-2-Clause, while its CurseForge page declares All Rights Reserved. This conflicting metadata was treated as insufficient permission to redistribute its files.
