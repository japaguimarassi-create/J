# Visual Reference Study — Dragon Ball Chronicles

Date: 2026-12-16
Target: Forge 1.20.1, Java 17, standalone runtime.

## Reference sources inspected

This is a visual analysis index, not a redistribution of third-party assets.

- JinGames Dragon Block C official page: https://main.jingames.net/minecraft-mods/dragon-block-c/
- DBC CurseForge gallery: https://www.curseforge.com/minecraft/mc-mods/jingames-dragon-block-c/gallery
- DragonMine Z Modrinth page and gallery: https://modrinth.com/mod/dragonminez/
- DragonMine Z modding wiki: https://dragonminez.com/wiki/Modding
- DBC Reimagined resource pack: https://modrinth.com/resourcepack/dbc-reimagined
- Diogo92's DBC HD resource pack: https://modrinth.com/project/diogo92s-dragon-block-c
- DragonMine Z HD Texturepack: https://www.curseforge.com/minecraft/texture-packs/dmz-hd-texturepack

## Findings translated into our own visual language

### Character silhouettes
- Hair is a defining silhouette, not a flat helmet-like cap. Build layered, directional spikes with separate geometry and readable negative spaces.
- Preserve the iconic broad torso, compact waist, powerful legs and expressive face proportions while keeping Minecraft-readable block geometry.
- Outfits must be character-specific: gi folds, undershirt, belt/tails, boots, gloves, armor plates and insignias need separate material regions.
- Races need different head/body silhouettes; recoloring a shared generic body is insufficient.
- Form changes should affect hair geometry, eye/face details, aura, palette and animation state—not only a single color swap.

### Texture treatment
- Use hand-authored pixel clusters with controlled outlines, deliberate light direction and material-specific roughness.
- Character atlas target: 128x128 minimum for base skins; 256x256 or 512x512 for unique named NPCs and close-up models. Do not upscale low-resolution source art and call it HD.
- Keep texture density consistent across skin, cloth, leather, metal, organic surfaces and energy.
- Add subtle hue variation in shadows and highlights; avoid generic noisy gradients, random dithering and flat single-color fills.
- Create original atlases from design notes and canonical visual references. Do not copy or trace DBC/DMZ texture files.

### Aura and Ki effects
- Layered, animated energy silhouettes: outer soft glow, inner sharp tongues, sparks and short-lived streaks.
- Different energy identities: warm gold, deep blue-white, violet, green, crimson and neutral white. Each needs its own motion profile and particle palette.
- Use additive translucent render layers and custom animation curves; never use a static neon outline as the complete effect.

### World architecture and blocks
- Kame House: coral-pink plaster, saturated vermilion roof, ivory trim, teal glass, sunlit tropical island and handcrafted dock.
- Kami's Lookout: floating circular platform, layered colored underside, pale stone, gold accents, trimmed trees and cloud support.
- Capsule Corp: rounded white/blue panels, blue glass, clean industrial seams, readable capsule insignia motifs.
- Namek: turquoise/emerald sky and water, pale-lilac stone, bulbous alien trees, organic village forms and distinct terrain palette.
- Red Ribbon facilities: disciplined military geometry, red/white/charcoal palette, signage and modular industrial details.
- Hyperbolic Time Chamber: restrained white void, pale stone, distant horizon, warm door accents and sparse environmental storytelling.

### Modeling and animation
- Use custom humanoid models with separate hair, face, torso, hands, boots, armor and aura anchors.
- Build animation clips for idle, guard, locomotion, flight, charge, melee, beam cast, hit reactions, knockback, landing, recovery and transformation.
- Animation must be driven by a runtime skeleton/controller and synchronized safely; merely storing JSON clips is not an implemented animation system.
- Structures should be authored as reusable palettes/templates and placed through worldgen or explicit structure commands.

## Production asset rules

1. Images from DBC/DMZ are visual references only unless a specific asset license explicitly permits reuse and all license conditions are met.
2. DBC's official texture-pack addon explicitly prohibits reuse, redistribution and using its textures as a base. DBC's CurseForge project is marked All Rights Reserved.
3. DMZ is GPL-3.0-or-later, but that does not grant rights to copy unrelated Dragon Ball artwork or other authors' assets. Keep a clean-room implementation and record any code/assets separately if licensing is ever considered.
4. Every Chronicle texture/model must be authored from scratch, with a source note describing the visual traits studied and the implementation decisions.
5. No texture is "final" until checked on the actual model UVs, in-game lighting, inventory icons and multiple camera distances.
6. Reference collection is curated by asset class: characters, races, forms, faces, outfits, items, auras, mobs, structures, biomes, dimensions, UI and animation. Avoid a random untagged dump of thousands of files.

## First image review set

- DBC character transformations: https://i.ytimg.com/vi/OzwLUpcmFs0/maxresdefault.jpg
- DBC Super Saiyan gameplay reference: https://pimg.1px.tw/grant88/1588218970-3689588361.jpg
- DBC Kami's Lookout screenshot: https://i0.wp.com/www.thearcadecorner.com/wp-content/uploads/2017/06/dragon-block-c-1.jpg?fit=780%2C402&ssl=1
- DMZ Kame House build screenshot: https://pbs.twimg.com/media/HB4RwRLWUAEfhE8.jpg
- DMZ HD character texture showcase: https://media.forgecdn.net/attachments/description/null/description_357e2d15-411b-4aeb-9c4a-d764365ea763.png
- DBC Reimagined resource-pack showcase: https://cdn.modrinth.com/data/nZdsLVQX/images/d4498c475788422b22902e384ce3de649f321e65.png
- DBC aura reference: https://i.imgur.com/D3Ys2AH.png

## Immediate implementation order

1. Replace generic humanoid renderers with a custom model pipeline and per-race/character geometry.
2. Build texture atlas sets for Goku, Vegeta, Piccolo, Freeza, Gohan, Trunks, Bulma, Roshi, Cell, Boo and original observer NPCs.
3. Add transformation-specific hair/body/face/aura variants with explicit material palettes.
4. Build architecture kits for Kame House, Lookout, Korin Tower, Goku House, Capsule Corp, Namek village and Red Ribbon base.
5. Add creature-specific geometry and texture atlases for Saibamen, soldiers, Frieza Force units, Namekian villagers, dinosaurs and saga bosses.
6. Connect skeleton animations, effects and AI to the actual entity renderers.
7. Validate every asset in a running Forge client and on a dedicated server before release.

## Honesty / current status

The links and screenshots above are a first curated reference set, not thousands of locally downloaded images. This document records the visual study and production rules; it does not claim that all listed models, textures or animations have already been produced or integrated.
