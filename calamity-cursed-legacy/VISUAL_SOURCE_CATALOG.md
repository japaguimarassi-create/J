# Source-led visual reconstruction — Cursed Legacy

## Reference policy

The original game is CALAMITY [EARLY ACCESS] by Sushi Deluxe Studios. The project uses publicly visible screenshots, official public listings and public gameplay footage as references, then creates original Minecraft-native artwork. It does not extract textures, meshes, animations or data from the Roblox client, and does not repackage the original images.

## Public source screenshots and what they establish

| Source image | Reference | Reconstructed Minecraft target |
|---|---|---|
| Character creator, nine-step Technique selection screen | https://robloxcalamity.org/img/shots/technique-list.webp | Character creator frame, progress strip, choice cards, avatar preview and summary pane |
| Side selection screen | https://calamity-wiki.wiki/images/articles/calamity-character-creation-side-screen.png | Jujutsu Sorcerer and Curse User choice cards |
| Shrine skill-tree screen | https://bloxwaypoint.com/assets/games/calamity/gameplay-skill-tree.webp | Top tabs, branching node canvas, selected-node detail pane and respec footer |
| Inventory screenshot | https://bloxwaypoint.com/assets/games/calamity/gameplay-inventory.webp | Equipment/body area, center storage grid, category tabs, Rika storage and selected-item pane |
| Black Market hideout | https://bloxwaypoint.com/assets/games/calamity/gameplay-black-market.webp | Market stock list, seller detail area, safe-zone treatment and phone-contract context |
| Combat against a curse in The Deep Drain | https://bloxwaypoint.com/assets/games/calamity/gameplay-combat.webp | HP, Stamina, CE, Output and Zone bars, objectives, hotbar and curse combat backdrop |
| CALAMITY official visual icon | https://bloxwaypoint.com/assets/games/calamity/official-icon.webp | Color and lighting mood reference only; original image is not bundled |
| Technique showcase montage | https://robloxcalamity.org/img/video/cx4V93ivv4c.webp | Color/shape studies for Projection, Rika, Ten Shadows and related effects |

## Original individual icon references

The following small monochrome clan/path/flaw images are publicly visible in the guide. The atlas uses new pixel-art interpretations, not those original bitmaps.

- Clans: https://bloxwaypoint.com/assets/games/calamity/icons/clan-no-lineage.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/clan-fujiwara.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/clan-sugawara.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/clan-okkotsu.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/clan-itadori.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/clan-kugisaki.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/clan-fushiguro.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/clan-gojo.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/clan-zenin.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/clan-kamo.webp
- Paths: https://bloxwaypoint.com/assets/games/calamity/icons/path-sorcerer.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/path-barely-any-cursed-energy.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/path-overwhelming-cursed-energy.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/path-no-cursed-energy.webp
- Named flaws: https://bloxwaypoint.com/assets/games/calamity/icons/flaw-ravenous.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/flaw-slow-learner.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/flaw-short-winded.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/flaw-frail.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/flaw-sluggish.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/flaw-shallow-well.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/flaw-glass-jaw.webp ; https://bloxwaypoint.com/assets/games/calamity/icons/flaw-sparkless.webp

## Original icon atlas included in this mod

File: src/main/resources/assets/calamity/textures/gui/reference_icons.png
Dimensions: 384x240 pixels; layout: 8 columns by 5 rows; each icon region: 48x48 pixels.

The forty new original glyphs map as follows:
- Clan icons: 10.
- Path icons: 4.
- Named flaw icons visible in the source guide: 8.
- Innate trait icons: Six Eyes, Sukuna's Vessel, Chosen by the Sparks, Unmatched Prodigy and Soul Perception.
- Perks named in accessible public material: Iron Body, Tireless and Last Stand.
- Curse Level 30 keystones: Black Flash Adept, Haemorrhage, Sky Juggler, Glass Cannon, Riposte, Afterimage, Pack Leader and Gravity Well.
- Skill-node, life-mode, side, inventory and world-location glyph mappings reuse the closest original atlas symbol rather than inventing unsupported official icon labels.

## Weapon references

The current public guide names nine weapons: Katana, Tanto, Scepter, Glaive Staff, Glock, Bow, Inverted Spear of Heaven, Dual Pistols and Mei Mei's Axe. The broader reference list also names Rapier, Kamutoke, Cataclysmic Chain, Playful Cloud, Chain of a Thousand Miles, Soul Split Katana and Inventory Curse. The mod registers all sixteen as visual-only items; each newly added tool has its own generated Minecraft inventory texture and model. Reference: https://robloxcalamity.com/weapons/

## Panels generated by Gradle

The build creates original panel backgrounds for Main Menu, Character Creator, Side Select, Clan Select, Path Select, Technique Select, Skill Tree, Inventory, Black Market, World Map, Shrine Menu and Combat HUD. Existing Central HUD and Binding Vow panels remain in place.

Visual references for the world map are incomplete; the generated map panel is a schematic, original Minecraft layout rather than a trace. The combat, inventory and market panels reconstruct visible layout patterns, not the exact pixel bitmap.

## Known source gaps

- The public guide describes fourteen total flaws, but only eight are individually named and visually referenced. The remaining six are not invented or mislabeled.
- The complete original map has not been publicly released as a standalone image.
- Full model sheets for the characters, NPCs, curses, bosses, shikigami, clothing catalog and animation frames are not available in the public references used here.
- Public technique showcases provide only selected frames, not complete texture or animation atlases.
- The exact weapon list and tool names may change during Early Access; the guide notes that some weapon information is incomplete.

## Technical integration

The generator runs inside the Forge Gradle build and writes resources to build/generated/resources/calamityVisuals. No runtime image downloads are performed. The Java class VisualAssetAtlas exposes named icon lookups and panel resource locations to future screens.
