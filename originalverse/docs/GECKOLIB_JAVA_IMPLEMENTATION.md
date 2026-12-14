# GeckoLib 4 — OriginalVerse Java Edition implementation

Target: Minecraft Java Edition 1.20.1, Forge 47.4.28, Java 17 and GeckoLib Forge 4.8.6.

## Runtime integration
- NPC and creature entities implement GeckoLib 4 GeoEntity.
- Entity renderers extend GeoEntityRenderer and select a GeoModel dynamically.
- Creature and NPC models are selected by their individual archetype IDs; their geometry files are generated from the matching family or role template and include deterministic silhouette details.
- Controllers provide idle/walk locomotion and triggerable attack, hurt, special and wave animations.

## Assets
The generator writes model files under assets/originalverse/geo/entity and animations under assets/originalverse/animations/entity. Textures keep the existing originalverse namespace paths. These are GeckoLib's Java-side model resources and are not Bedrock addon assets.

The external HD pack scales entity texture PNGs to 512 px and block/item textures to 128 px. It converts automatic box UV mappings into explicit north/south/east/west/up/down face rectangles, scales both UV origins and uv_size values, and updates geometry texture dimensions to match.

## Honest scope
The 44 archetype-specific models are first-pass procedural GeckoLib rigs. Each creature and NPC archetype has its own geometry file with deterministic silhouette details, generated from 12 family and six role templates. Runtime uniform scaling is applied by the renderer from each creature's size class, not by changing cube dimensions or UV layouts. The models are not yet individually hand-sculpted Blockbench assets. Actual player phenotype rendering, armor/accessory layers, and visual verification inside Minecraft remain pending. CI compilation is not the same as live in-game validation.
