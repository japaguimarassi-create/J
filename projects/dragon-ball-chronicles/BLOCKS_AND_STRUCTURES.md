# Blocks and structures — first playable content layer

## Registered blocks
- Kame House Coral Plaster
- Capsule Corporation Composite
- Capsule Corporation Blue Panel
- Namekian Carved Stone
- Red Ribbon Alloy
- Divine Sandstone
- Ki Crystal Ore
- Red Terrace Tile

Each block has its own original 32x32 pixel material texture, blockstate, cube model and item model. The textures use custom material cues: plaster grain, manufactured panel seams, carved stone joints, industrial alloy, sandstone grain, crystalline facets and roof-tile bands.

## Structures in the world catalog
- Kame House Island
- Capsule Corporation / West City
- Kami's Lookout
- Namekian Village
- Red Ribbon Base
- Beerus' Temple

The current structure catalog is a design/placement specification, not yet a world-generation implementation. The Kame House island has a separate detailed Blender master asset in Blendstra and a separate PINOC Gaussian-splat environment preview. Gaussian splats are not Forge block meshes and are not treated as a runtime dependency.

## Next implementation gates
1. Add block loot tables and mining drops.
2. Add creative tabs and structure blocks/items.
3. Implement jigsaw/template placement and biome/structure placement.
4. Build structures from the registered block palette and test chunk boundaries.
5. Replace initial player-UV skin drafts with entity-specific model UV atlases and inspect every side in-game.
