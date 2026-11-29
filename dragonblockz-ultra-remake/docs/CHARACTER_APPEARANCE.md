# Character appearance system

The appearance system uses original pixel-art textures and cubic geometry. Its four visual eras are separate selectable asset sets:

- **Classic:** martial-arts uniforms, warm cloth palettes, simple insignia and expressive silhouettes
- **Z:** Saiyan-style battle armor language, military uniforms, darker contrast, scouters and bio-organic accents
- **GT:** darker saturated materials, machine-mutant and bestial accents, metallic trims and tail-focused silhouettes
- **Super:** celestial blues, bright golds, refined armor and divine/angelic accents

These are original designs inspired by broad visual themes. No anime cels, official model sheets, DBC/DMZ textures, or game-ripped assets are reused.

Every one of the 24 selectable races has four 64x64 UV skin atlases and four 64x64 selection portraits: 96 race skins plus 96 era portraits. The active era selects both the player texture and portrait resource. Fifteen NPC/enemy/ally/mentor profiles each have four individual 128x128 era atlases, for 60 actor textures. The face system contains 36 transparent 64x64 decals from 2 noses × 3 mouths × 6 eye styles. Hair uses eight cubic 3D styles with eight tint colors. Each style is built from separate block-shaped model parts, not painted as a flat hair decal.

Commands:
- `/dbzur race <race_id>`
- `/dbzur appearance era <classic|z|gt|super>`
- `/dbzur appearance face <1-2> <1-3> <1-6>`
- `/dbzur appearance hair <1-8> <1-8>`
- `/dbzur appearance reset`

The in-game creator is opened with the **K** key (rebindable through Minecraft Controls).

The player appearance is stored in the progression capability and synchronized by the server. Press **K** in a world to open the Character Creator. The screen uses the selected era's portraits for its 24-race grid, applies race selection immediately, and cycles nose, mouth, eye, hair style and hair color choices through server commands. The four era tabs also update the player's active visual era. Race-specific geometry includes Namekian antennae, Arcosian/Demon horns, Majin head tentacles, divine halos and Saiyan tails. Asset generation is deterministic and runs before Gradle; `validateVisualAssets` verifies the expected PNG counts and dimensions.

Counts: 60 actor-era atlases, 96 race skin atlases, 96 portraits, 36 face decals and one 64x64 hair atlas (289 original PNG resources).
