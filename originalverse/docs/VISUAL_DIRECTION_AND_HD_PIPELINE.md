# OriginalVerse — Visual Direction and HD Asset Pipeline

## Art direction

OriginalVerse uses an original Minecraft-compatible fantasy/anime hybrid style. DMZ HD Texturepack 2.1 and Ultimate JujutsuCraft are references for technical ambition and presentation only. Their textures, models, animations, names, and other assets must not be copied or redistributed.

### Required visual characteristics

- Species must have distinct silhouettes and anatomy, not only recoloured player skins.
- Hybrids must inherit visible traits from both lineages. Each compatible pairing targets at least four distinct phenotypes with different facial, body, surface, and accessory traits.
- NPC archetypes need role-specific silhouettes, clothing, equipment, and facial identity.
- Creatures and bosses need individual geometry, proportions, surface language, and readable attack poses.
- Clothing and armour should use layered UV regions and material-aware shading.
- Energy effects need their own palette, particle language, telegraph, impact, and fade behaviour.
- Blocks and items retain Minecraft readability while using coherent material families.

## Texture resolution policy

- Entity texture targets: up to 512 px on the longest side.
- Special character and boss targets: 512–1024 px after bespoke painting and model UV validation.
- Block and item textures: up to 128 px by default.
- Small icons may remain 32–64 px where that preserves pixel readability.

Resolution is not a substitute for detail. Nearest-neighbour upscaling preserves existing pixel art and UV layouts but does not create new anatomical detail. New high-detail surfaces must be authored for the final model UVs.

## Current HD foundation

The script at tools/build_hd_resource_pack.py builds an HD distribution from the generated resource pack. It scales entity textures to a maximum 512 px long side and block/item textures to a maximum 128 px long side, preserving alpha, aspect ratio, animation-strip layout, and original file paths. Block and item surfaces receive restrained deterministic micrograin after scaling; this adds controlled material variation without changing silhouettes or alpha. Automatic box UVs are converted to explicit per-face rectangles and both UV origins and face sizes are scaled with the atlas. The archive includes a manifest describing every converted image.

This is a resolution-preserving foundation, not the final high-detail model system. NPC and creature entities now use GeckoLib 4 renderers with 44 archetype-specific procedural geometry files and idle, locomotion, attack, hit-reaction and special-action clips. These are still first-pass procedural rigs; hand-authored Blockbench anatomy, phenotype-aware player rendering and layered equipment remain the next visual milestones.

## Validation gates

1. Every texture path resolves from a registered model or item.
2. Every geo model references a texture with matching UV dimensions.
3. No phenotype is a duplicate image or recolour-only substitute.
4. Animation controllers do not run server-side rendering code.
5. Texture atlases preserve alpha and animated frame boundaries.
6. Resource pack loads under Minecraft 1.20.1 (pack_format 15).
7. Mod compilation and in-game renderer checks are reported separately.
