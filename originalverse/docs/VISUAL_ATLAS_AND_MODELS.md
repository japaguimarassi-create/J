# OriginalVerse — visual atlas and model contract

## Art direction

The resource pack uses original, high-detail Minecraft-compatible artwork. The DMZ HD Texturepack and Ultimate JujutsuCraft were used only as visual/technical references for production quality, UV texture work, modeled silhouettes and animation systems. Their textures, models, animation files, code and other assets are not included or copied.

## NPC and creature atlases

The visual-overhaul generator creates:
- 80 NPC textures (20 archetypes × 4 visual variants).
- 24 creature textures (one for each current creature archetype).
- 128×128 RGBA atlas dimensions for both groups.
- Matching texture copies under generated mod resources and the standalone pack.
- A visual_manifest.json file containing dimensions and atlas-region metadata.

Player and hybrid skin assets retain their previous 64×64 layout in this milestone.

## Custom model layers

Two registered model layers are used:
- originalverse:npc#main
- originalverse:creature#main

The layers are registered through Forge EntityRenderersEvent.RegisterLayerDefinitions and baked in the entity renderer constructors.

### Creature UV regions

| Part | UV origin | Cube dimensions |
|---|---:|---:|
| Head | 0, 0 | 8 × 8 × 8 |
| Body | 40, 0 | 8 × 12 × 4 |
| Arms | 72, 0 / 92, 0 | 4 × 12 × 4 |
| Legs | 0, 36 / 20, 36 | 4 × 12 × 4 |
| Horn pair | 44, 40 / 54, 40 | 2 × 5 × 2 |
| Wings | 72, 40 / 92, 40 | 8 × 6 × 1 |
| Tail | 0, 64 | 2 × 8 × 2 |
| Shell | 12, 64 | 9 × 6 × 4 |
| Fin | 40, 64 | 4 × 8 × 1 |
| Crest | 56, 64 | 6 × 5 × 3 |
| Spore cap | 76, 64 | 12 × 3 × 10 |

### NPC UV regions

| Part | UV origin | Cube dimensions |
|---|---:|---:|
| Head | 0, 0 | 8 × 8 × 8 |
| Body | 40, 0 | 8 × 12 × 4 |
| Arms | 72, 0 / 92, 0 | 4 × 12 × 4 |
| Legs | 0, 36 / 20, 36 | 4 × 12 × 4 |
| Hood | 76, 32 | 10 × 4 × 10 |
| Mantle | 0, 88 | 12 × 5 × 6 |
| Robe | 40, 88 | 10 × 14 × 6 |
| Apron | 40, 64 | 8 × 9 × 1 |
| Shoulder armor | 76, 64 | 6 × 4 × 5 |
| Satchel | 104, 80 | 3 × 6 × 3 |
| Crown | 0, 112 | 8 × 3 × 8 |
| Beard | 38, 112 | 6 × 4 × 2 |
| Staff | 64, 112 | 2 × 12 × 2 |

UV origins are the texOffs values in the corresponding Java model. The texture generator's zone map describes their artwork regions.

## Runtime behavior

Creature IDs toggle family geometry such as wings, horns, tails, shells, fins, crests and fungal caps, with corresponding idle motion and movement animation. NPC archetypes toggle equipment, clothing silhouettes and props based on role.

This is an extensible shared-rig architecture. It deliberately does not claim fully unique skeletal rigs or animation controllers for every individual archetype. Future model expansion can split families into separate rigs without changing the atlas generation contract.

## Validation

tools/tests/test_visual_overhaul.py checks 128×128 dimensions, resource embedding, image uniqueness, manifest content, archive membership and preservation of player-skin dimensions. The main resource-pack contract tests continue to validate catalog counts, existing block/item resolutions and the pack archive.
