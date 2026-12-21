# Visual reconstruction — Cursed Legacy

This pass creates original, Minecraft-native pixel-art interpretations of public CALAMITY [EARLY ACCESS] references. It does not extract or redistribute Roblox textures, meshes, or proprietary game files.

## Included visual layer

- **9 weapon items:** Katana, Tanto, Scepter, Glaive Staff, Glock, Bow, Inverted Spear of Heaven, Dual Pistols, and Mei Mei's Axe.
- **12 technique sigils:** Inverse, Cursed Energy Discharge, Boogie Woogie, Disaster Flames, Blood Manipulation, Projection Sorcery, Technique Extinguishment, Cursed Spirit Manipulation, Copy/Rika, Ten Shadows, Limitless, and Shrine.
- **11 status icons:** health, cursed energy, output, Yen, vow Links, curse level, stamina, RCT, Black Flash, ZONE, and grade.
- **7 effect sprites:** cyan/red/purple energy orbs, cursed slash, shockwave, disaster flame, and Black Flash.
- **2 screen plates:** central HUD and Binding Vow builder.
- **9 item model JSON files**, English and Brazilian Portuguese item names, and a visual manifest.

## Build integration

The Gradle task `generateCalamityVisuals` creates the PNG textures and item model resources under `build/generated/resources/calamityVisuals`. The generated directory is registered as a main resource source and is processed into the mod JAR by `processResources`. No runtime network download is required.

The central HUD uses the generated panel, four status icons, and a technique-specific sigil when the profile ID matches a known technique. The Binding Vow screen uses its generated panel and the vow-Link icon.

## Functionality boundary

The nine weapons are currently registered visual inventory items and appear in the **Cursed Legacy Arsenal** creative tab. They do **not** yet implement their full attack chains, charged attacks, hit detection, projectiles, animation events, or balance. Technique sigils and particle textures are resources; their combat renderers, technique trees, NPC/boss models, character creation visuals, maps, and complete animations are not part of this pass.

The 12-technique inventory and nine-weapon list are based on public community references. Where exact source-game art was not publicly available, all pixel art uses original silhouettes, symbols, and colors.
