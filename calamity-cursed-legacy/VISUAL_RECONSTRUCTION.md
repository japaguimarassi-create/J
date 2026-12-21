# Visual reconstruction — Cursed Legacy

This asset pass is an original Minecraft-native reconstruction based on publicly visible CALAMITY [EARLY ACCESS] screenshots, guide images and gameplay references. It does not extract or redistribute the Roblox client, meshes, textures, animations or proprietary game files.

## Reviewed assets in this revision

- **16 weapon/tool items** with individual transparent 64x64 sprites drawn by the Gradle generator and 16 item-model JSON files.
- **12 technique sigils** at 64x64.
- **11 status icons** for health, cursed energy, output, Yen, vow Links, curse level, stamina, RCT, Black Flash, Zone and grade.
- **7 particle sprites** for energy orbs, cursed slashes, shockwaves, Disaster Flames and Black Flash.
- **59 mapped icon glyphs** in a 256x256 atlas: 10 clans, 4 paths, 8 publicly named flaws, 5 innate traits, 3 perks, 8 keystones and 21 skill nodes. Existing side, life, inventory and world categories reuse explicit aliases instead of occupying incorrect atlas cells.
- **12 boss portraits** in a dedicated 256x192 atlas, arranged as a 4x3 grid of 64x64 cells.
- **21 panel textures**: 19 redesigned panels (Main Menu, Central HUD, Binding Vow builder, Character Creator, Side Select, Clan Select, Path Select, Technique Select, Skill Tree, Inventory, Black Market, World Map, Shrine Menu, Journal, Mission Board, Boss Roster, Settings, Credits and Loading), plus Phone and Combat HUD.
- English and Brazilian Portuguese labels for every registered weapon/tool and the boss archive.

The resulting JAR is expected to contain **69 valid PNG resources** and **16 item-model JSON files**. The build generates a validation manifest with exact atlas dimensions, cell sizes and generated resource counts.

## What was corrected

1. The old icon helper assigned boss/domain identifiers to positions that were also used by skill icons. The new 59-cell map follows the actual atlas order; boss portraits have their own atlas and renderer.
2. Icon sampling now uses 32x32 source cells in a 256x256 atlas, not the stale 16x16 coordinates.
3. Weapon sprites now use transparent, separate item silhouettes. The GitHub Python atlas has distinct Dual Pistols, Cataclysmic Chain, Chain of a Thousand Miles and three-section Playful Cloud designs; Gradle validates and extracts that atlas, or draws an offline fallback.
4. The old panel backgrounds were mostly empty wireframe boxes. The new panel generator draws 21 screen-specific compositions with distinct layouts, frames, slots, status bars, skill nodes and cards.
5. The 12 boss portraits are now available through BossPortraitAtlas and are displayed by the Boss Roster screen, which is reachable from the Central HUD.

## Build integration

The committed PNG build input is visual-source/atlases/reference_icons.png. The GitHub workflow also runs tools/generate_visual_assets.py, which produces a transparent 16-item weapon atlas and a detailed 12-portrait boss atlas; Gradle validates and consumes those generated atlases when present. If either optional atlas is absent, Gradle draws a self-contained fallback. All 21 screen panels are generated from deterministic, panel-specific drawing routines. The build writes visual_source_validation.json into generated resources; no ZIP archive or runtime network download is required.

VisualAssetAtlas exposes category/id lookups for the 59 glyphs and domain sigils. BossPortraitAtlas exposes portrait lookups by boss ID. The Boss Roster can be opened from the Central HUD.

## Visual scope and limitations

The 16 weapon/tool items are still inventory visuals; their complete attack chains, damage rules, hit detection, projectiles, animation events, cooldowns and balance are not implemented by this image pass. The Boss Roster displays reference portraits but does not create boss entities or combat AI. The Main Menu, Character Creator, Clan/Path/Technique selection, Skill Tree, Inventory, Black Market, World Map, Shrine, Journal, Mission Board, Settings, Credits and Loading panels are generated assets; those full gameplay screens are not all wired yet.

The available public guide lists 14 flaws but only names and visually identifies eight. The six unknown names are not fabricated. The public sources also do not provide a complete original world-map image, full character/NPC/boss model sheets, every clothing texture or complete animation sheets; the relevant Minecraft art remains an original interpretation where direct visual references are incomplete.

## Validation boundary

GitHub Actions validates Java compilation, Gradle resource generation and unit tests. The atlas files are also inspected independently for dimensions and PNG decoding. This does not replace launching Minecraft and visually testing each screen in a live client; in-game runtime validation remains a separate step.
