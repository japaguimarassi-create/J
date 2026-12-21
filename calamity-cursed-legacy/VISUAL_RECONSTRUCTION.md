# Visual reconstruction — Cursed Legacy

This is an original Minecraft-native visual asset layer based on public screenshots and gameplay references for CALAMITY [EARLY ACCESS]. It is not a dump or direct copy of Roblox files.

## Included

- 9 primary weapon items and their item models.
- 12 technique sigils, 11 status icons and 7 particle sprites.
- 40-icon atlas: 10 clans, 4 paths, 8 publicly named flaws, 5 named innate traits, 3 documented perks and 8 named keystones, plus reusable skill, side, life, inventory and world glyph mappings.
- 12 generated panel backgrounds: Main Menu, Character Creator, Side Select, Clan Select, Path Select, Technique Select, Skill Tree, Inventory, Black Market, World Map, Shrine Menu and Combat HUD.
- Existing Central HUD and Binding Vow panel textures.
- A documented reference catalog with original public source links and known gaps.

## Source capture and fidelity limits

See VISUAL_SOURCE_CATALOG.md. Original screenshots are reference-only. The generated atlas is newly drawn pixel art inspired by visible symbols, the public menus and the game's color language. The 12 panel backgrounds are Minecraft-ready layouts, not pixel copies of the source screenshots.

The public guide names 14 flaws but only eight names and icons are exposed in the accessible source table. Only those eight are included. No official complete world map image, complete boss/curse model sheets or full clothing/animation atlases were publicly available in the sources inspected.

## Gradle integration

The Gradle task generateCalamityVisuals creates the PNG resources under build/generated/resources/calamityVisuals. The generated directory is registered as a main resource source and is packed by processResources. The 40-icon PNG atlas is stored in the normal resource tree and is included in the JAR.

## Current functionality boundary

Weapon registry items remain visual inventory items; they do not yet implement full movesets, damage, hit detection, projectiles or animations. The new panels and atlas are resources, not completed screens. VisualAssetAtlas provides named icon and panel lookup helpers for the next GUI implementation pass.
