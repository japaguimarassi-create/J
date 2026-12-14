# GeckoLib 4 — OriginalVerse Java Edition implementation

Target: Minecraft Java Edition 1.20.1, Forge 47.4.28, Java 17 and GeckoLib Forge 4.8.6.

## NPC and creature rendering
- NPC and creature entities implement GeckoLib 4 GeoEntity.
- Entity renderers extend GeoEntityRenderer and select a GeoModel by archetype ID.
- The generator creates 24 creature models and 20 NPC models from 12 creature-family and six NPC-role templates.
- Controllers provide idle/walk locomotion and triggerable attack, hurt, special and wave animations.
- Creature size is applied in the renderer so geometry UV coordinates remain stable.

## Player phenotype skin layer
- A Forge EntityRenderersEvent.AddLayers listener attaches a PlayerPhenotypeLayer to both standard and slim player renderers.
- The layer copies the live PlayerModel pose/animation state and draws the chosen species/hybrid skin over the player model.
- Helmet, chest, leg and boot armor masks the corresponding overlay parts so the skin does not draw through equipped armor.
- The server synchronizes a validated resource path keyed by player UUID. The profile is sent on profile saves, player login and player tracking.
- The current system is a skin/texture layer, not a separate animated anatomical model. Species-specific tails, wings, horns, proportions, face geometry and accessory attachment bones remain planned.

## Asset format and HD resource pack
The generator writes model files under assets/originalverse/geo/entity and animations under assets/originalverse/animations/entity. Textures keep the originalverse namespace paths. These are GeckoLib's Java-side model resources, not a Bedrock addon.

The HD pack scales entity texture PNGs to 512 px and block/item textures to 128 px. It converts shorthand box UV mappings into explicit north/south/east/west/up/down face rectangles, scales both UV origins and uv_size, and updates model texture dimensions. Nearest-neighbour scaling preserves the existing pixel artwork; it does not invent new painted detail.

## Scope
The 44 archetype-specific models are original procedural first-pass GeckoLib rigs with deterministic silhouette details. They are not yet individually hand-sculpted Blockbench projects. Live Minecraft visual QA remains necessary for model proportions, animation blending, armor combinations, lighting and multiplayer presentation. CI compilation is not equivalent to an in-game test.
