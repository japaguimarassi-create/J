# Chronicle visual direction

## Visual target
A Dragon Ball action-RPG look translated into a readable, high-detail Minecraft-compatible character pipeline: strong silhouettes, saturated signature colors, clean ink-like edges, large readable cloth folds, hard cel-shadow bands, restrained material highlights, and distinct anatomy/material language per species. The result is deliberately not vanilla Minecraft pixel art and not a generic AI-generated fantasy style.

## Reference comparison
- Official Dragon Ball character model sheets use front/back turnarounds, controlled color swatches, and repeatable material colors for hair, skin, eyes, cloth and boots. The Goku sheet reference is useful for its separated palette and construction views: https://i.pinimg.com/originals/b2/da/85/b2da8566b286fb518894408f214f7517.jpg
- Dragon Block C fan texture examples show the familiar block-bodied presentation and bold character colors, but often rely on broad flat panels. Our new direction retains the block-model readability while adding more deliberate shadow planes, seam accents, material separation and character-specific palettes: https://i.imgur.com/e60NkIM.png
- Dragon Ball Z: Kakarot model renders demonstrate the value of sculpted folds, muscular silhouette and strong material highlights: https://i.imgur.com/ic2kK3el.png
- The official Dragon Ball site interview explains that Toyotarou uses both cel-like anime coloring and brush-style gradation; Chronicle uses cel-shadow blocks as the default and reserves controlled gradients for polished materials and energy effects: https://en.dragon-ball-official.com/news/01_3370.html

## Original texture batch 01
- Goku Classic: orange gi, deep navy undershirt and sash, blue wrist/boot accents, warm skin, dark spiky hair.
- Vegeta Saiyan: navy bodysuit, pale segmented armor, gold abdominal plate and white gloves/boots.
- Piccolo Guardian: Namekian green skin, purple gi, blue sash, white cape/turban accents and red/pink muscle patches.
- Frieza Final: pearl-white bio-armor, violet organic plates, glossy purple highlights and crimson eyes.
- Shared material palette: gi orange, deep ki blue, Saiyan gold, Namek green, Frieza pearl, bio purple, Capsule white/blue, temple stone, Red Ribbon red, cyan/magenta ki.

## Texture contract
The four character PNGs are 128x128 nearest-neighbor upscales of a 64x64 player UV layout. They are original first-pass base-layer skins; they are not final 3D model atlases and still need model-specific overlay geometry, emissive passes and renderer assignment before appearing in-game. Keep the UV layout stable and do not paint outside mapped islands.

## Quality gates
1. Confirm UV orientation on a reference humanoid model.
2. Inspect front, back, side and limb faces in-game.
3. Check that each character remains recognizable at 8–12 blocks away.
4. Verify palette contrast in daylight, caves and aura lighting.
5. Add damaged, alternate outfit and transformation variants as separate textures; never overwrite the base skin.
