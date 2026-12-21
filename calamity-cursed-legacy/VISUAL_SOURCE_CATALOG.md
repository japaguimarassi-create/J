# Source-led visual reference catalog — Cursed Legacy

## Reference policy

The original game is CALAMITY [EARLY ACCESS] by Sushi Deluxe Studios. Public screenshots, public guide images and gameplay footage are used as visual references. Minecraft assets in this repository are newly drawn or generated interpretations; original Roblox client files are not extracted, redistributed or fetched at runtime.

## Public screenshot references

| Original visual | Public reference | Minecraft reconstruction |
|---|---|---|
| Nine-step character creator and Technique selection | https://robloxcalamity.org/img/shots/technique-list.webp | Nine-stage progress strip, selection cards, preview panel and build summary |
| Side selection | https://calamity-wiki.wiki/images/articles/calamity-character-creation-side-screen.png | Sorcerer and Curse User faction cards |
| Skill Tree | https://bloxwaypoint.com/assets/games/calamity/gameplay-skill-tree.webp | Top tabs, branching node canvas, details pane and footer controls |
| Inventory | https://bloxwaypoint.com/assets/games/calamity/gameplay-inventory.webp | Equipment, storage grid, category tabs, Rika storage and item details |
| Black Market | https://bloxwaypoint.com/assets/games/calamity/gameplay-black-market.webp | Stock list, seller details and phone-contract context |
| Combat / The Deep Drain | https://bloxwaypoint.com/assets/games/calamity/gameplay-combat.webp | HP, Stamina, CE, Output, Zone, objectives and hotbar composition |
| Official visual icon | https://bloxwaypoint.com/assets/games/calamity/official-icon.webp | Color and lighting reference only |
| Technique showcase montage | https://robloxcalamity.org/img/video/cx4V93ivv4c.webp | Shape and color studies for Projection, Rika and Ten Shadows |

## Original icon reference families

The public guide exposes small monochrome icons for clans, paths and some flaws. The Minecraft atlas reinterprets those visual concepts with new pixel art rather than embedding the source bitmaps.

- **10 clans:** No Lineage, Fujiwara, Sugawara, Okkotsu, Itadori, Kugisaki, Fushiguro, Gojo, Zenin and Kamo.
- **4 paths:** Sorcerer, Barely Any Cursed Energy, Overwhelming Cursed Energy and No Cursed Energy.
- **8 individually named flaws:** Ravenous, Slow Learner, Short Winded, Frail, Sluggish, Shallow Well, Glass Jaw and Sparkless.
- **5 innate traits:** Six Eyes, Sukuna's Vessel, Chosen by the Sparks, Unmatched Prodigy and Soul Perception.
- **3 documented perks:** Iron Body, Tireless and Last Stand.
- **8 keystones:** Black Flash Adept, Haemorrhage, Sky Juggler, Glass Cannon, Riposte, Afterimage, Pack Leader and Gravity Well.
- **21 node symbols:** Start, Predator's Stride, Tool Master, Nothing to Read, Thick Hide, Flesh Mends, Barrier Breaker, Sorcerer Killer, Walk Out, Barrier Crash, Null Body, Rush, Hook Shot, Upkick, Triple Kick, Axe Kick, Bullet Barrage, Divergent Fist, Flurry, Drop Kick and Clean Read.

The current guide states that the creator has fourteen total flaws, but only eight are individually named and illustrated in the inspected public source. The six unidentified flaws are deliberately omitted instead of guessed.

## Weapon and tool references

The main weapon reference lists Katana, Tanto, Scepter, Glaive Staff, Glock, Bow, Inverted Spear of Heaven, Dual Pistols and Mei Mei's Axe. The broader public reference list also names Rapier, Kamutoke, Cataclysmic Chain, Playful Cloud, Chain of a Thousand Miles, Soul Split Katana and Inventory Curse. Reference: https://robloxcalamity.com/weapons/

All sixteen have separate Minecraft inventory textures and item models in this mod. Their visual designs are new pixel-art interpretations; the items do not yet implement full combat behavior.

## Stored source atlas and generated visual families

The only standalone PNG atlas kept as a GitHub build input is:

| File | Dimensions | Layout | Purpose |
|---|---:|---:|---|
| visual-source/atlases/reference_icons.png | 256x256 | 8x8, 32px cells | 59 mapped clan/path/flaw/trait/perk/keystone/skill glyphs |

All other visual families are generated deterministically during the Gradle build:

| Generated family | Dimensions | Layout | Count |
|---|---:|---:|---:|
| Weapon/tool sprites | 64x64 each | Separate transparent item sprites | 16 |
| Boss portraits | 256x192 | 4x3, 64px cells | 12 |
| UI panels | Mixed full-screen resolutions | One purpose-built layout per screen | 21 |

The Boss Portrait order is: Hanami, Jogo, Naoya Zenin, Ogi Zenin, Choso, Toji Fushiguro, Mammoth Curse, Reaper Mantis, Spider Mother, Frost Sovereign, Giant Centipede and Ditch Crawler.

## Panel and screen reconstruction

The 19 panel backgrounds are new pixel-art compositions. The Character Creator follows the public nine-step structure; the Side Select has two faction panels; Clan Select contains ten cards; Path Select has four cards; Technique Select has twelve cards; Skill Tree contains branching nodes and a details pane; Inventory uses equipment, item-grid and detail areas; Black Market, Journal and Mission Board use list/detail layouts; World Map is schematic because no complete public map image was found; Boss Roster has twelve portrait slots; Main Menu, Shrine, Settings, Credits and Loading have their own framing. Central HUD and Binding Vow builder use dedicated panels. Phone and Combat HUD retain their separately generated backgrounds.

## Known source gaps

- The complete original world map has not been made available as a standalone public image.
- The inspected references do not provide complete 3D character, NPC, shikigami, boss, clothing or animation model sheets.
- Public technique showcases provide selected frames, not complete texture or animation atlases.
- The original source game's weapon and content lists may change during Early Access; some public guides contain incomplete or conflicting entries.

## Build process

Gradle reads visual-source/atlases/reference_icons.png, validates its dimensions and decoding, and draws weapon/tool sprites, boss portrait cells and the 21 screen panels directly into generated resources. The generated visual_source_validation.json records atlas dimensions and output counts. The source icon atlas is a build input and is not loaded by Minecraft at runtime.
