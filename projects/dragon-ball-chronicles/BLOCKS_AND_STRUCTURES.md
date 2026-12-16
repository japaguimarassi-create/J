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

Each block has an original 32x32 pixel material texture, blockstate, cube model and item model. The textures use custom material cues: plaster grain, manufactured panel seams, carved stone joints, industrial alloy, sandstone grain, crystalline facets and roof-tile bands.

## Structures in the world catalog
- Kame House Island
- Capsule Corporation / West City
- Kami's Lookout
- Namekian Village
- Red Ribbon Base
- Beerus' Temple

The Kame House island also has a detailed Blender master asset in Blendstra and a separate PINOC Gaussian-splat environment preview. Gaussian splats are not Forge block meshes and are not treated as a runtime dependency.

## Next implementation gates
1. Add block loot tables and mining drops.
2. Add creative tabs and structure blocks/items.
3. Implement structure placement and biome/structure placement.
4. Build structures from the registered block palette and test chunk boundaries.
5. Replace initial player-UV skin drafts with entity-specific model UV atlases and inspect every side in-game.


## Expansão arquitetônica v2
- Família Coral Kame: reboco-base + tijolo de coral para alternar paredes, cantos e faixas de acabamento.
- Família Namekuseijin: pedra entalhada-base + tijolo de pedra para casas, muros e pisos.
- Os blueprints de escala e espaçamento estão em `STRUCTURE_LAYOUT.md` e `src/main/resources/data/chronicle/structure_blueprints_v2.json`.
- Próximas variantes planejadas: acabamento de telhado, painéis Cápsula, ligas Red Ribbon e arenito divino, sempre com função arquitetônica definida.
