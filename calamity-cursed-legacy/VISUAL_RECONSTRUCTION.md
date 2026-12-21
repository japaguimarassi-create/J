# Visual reconstruction — Cursed Legacy

This is an original Minecraft-native visual asset layer based on publicly visible screenshots, guide images and gameplay references for CALAMITY [EARLY ACCESS]. It is not a dump or direct copy of Roblox files.

## Included in the current build

- **16 weapon/tool inventory items** and 16 item-model JSON resources: the nine weapons from the main weapon guide plus Rapier, Kamutoke, Cataclysmic Chain, Playful Cloud, Chain of a Thousand Miles, Soul Split Katana and Inventory Curse.
- **12 technique sigils**, newly drawn as separate 64x64 PNGs.
- **11 status icons** for health, CE, output, Yen, vow Links, curse level, stamina, RCT, Black Flash, ZONE and grade.
- **7 particle/effect sprites** for cursed energy orbs, slashes, shockwaves, flames and Black Flash.
- **One 40-glyph atlas** (384x240; 8x5 layout; 48x48 cells) for 10 clans, 4 paths, 8 publicly named flaws, 5 named innate traits, 3 documented perks and 8 named keystones, with additional lookups for skill nodes, sides, life modes, inventory and world markers.
- **14 screen-panel textures**: central HUD, Binding Vow builder, Main Menu, Character Creator, Side Select, Clan Select, Path Select, Technique Select, Skill Tree, Inventory, Black Market, World Map, Shrine Menu and Combat HUD.
- English and Brazilian Portuguese display names for every registered item.
- A reference catalog with public original screenshot/icon URLs and the known evidence gaps.

The current generated-resource inventory contains **61 PNG files** and **16 item-model JSON files**.

## Reference coverage

See [VISUAL_SOURCE_CATALOG.md](VISUAL_SOURCE_CATALOG.md) for the source screenshots, individual clan/path/flaw references and the exact categories they support.

The atlas icons are newly generated pixel-art interpretations. The original source images remain reference-only and are not bundled. The 14 screen panels are newly constructed layouts based on the visible structure of the public screenshots; they are not pixel copies.

## Gradle integration

The Gradle task `generateCalamityVisuals` creates the item, sigil, status, particle, model and panel resources under `build/generated/resources/calamityVisuals`. This generated directory is registered as a main resource source and is packed by `processResources`. The 40-glyph atlas is stored in the normal resource directory and also packed into the JAR. There are no runtime image downloads.

The Java helper `VisualAssetAtlas` exposes icon lookups by category and ID, plus resource locations and blit support for each generated screen panel.

## Source gaps and evidence limits

- The public guide describes fourteen total flaws, but only eight are individually named and visually referenced. The remaining six are not invented or mislabeled.
- The complete original world map has not been made available as a standalone public image. The Minecraft map panel is explicitly schematic/original, not traced.
- Complete model sheets for characters, NPCs, curses, bosses, shikigami, clothing and animation frames were not available in the public references inspected.
- Technique showcases expose selected gameplay frames, not full texture or animation atlases.
- Weapon and tool names may change during Early Access; publicly reported acquisition details are incomplete.

## Functionality boundary

The 16 weapon/tool entries are inventory items with generated icons and models. Their complete attack chains, damage rules, hit detection, projectiles, animation events, cooldowns and balance are still separate implementation work.

The newly generated Main Menu, Creator, Clan, Path, Technique, Skill Tree, Inventory, Black Market, World Map, Shrine and Combat HUD panel images are resources, not fully connected gameplay screens. The Central HUD and Binding Vow screen remain the only currently connected custom screens in this pass. No in-game visual test has been claimed; the current validation target is the Forge Gradle build and unit-test workflow.
