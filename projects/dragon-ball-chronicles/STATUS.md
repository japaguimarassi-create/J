# Status — 2026-12-16

## Canon boundary
The campaign registry is intended to reach the latest officially published material available on the cutoff date, not speculative future events. Dragon Ball Super manga chapter 104 is the latest numbered chapter; chapter 105 is not available. The Toyotarou short promotional manga released in 2026 is indexed as a bonus extra, not a continuation chapter.

## Important implementation distinction
Data registries are not the same as completed gameplay. A character or boss entry means it is catalogued; it does not claim a complete 3D model, voice, AI, cinematic, or encounter is finished. Every feature must be marked as data-only, prototype, implemented, or game-tested.

## Required milestones
- [ ] Campaign data loader for all continuity tracks
- [ ] World/planet travel and unlocks
- [ ] Mission state machine and journal UI
- [ ] Character spawn profiles and dialogue
- [ ] Boss AI and encounter director
- [ ] Native animation controller and event-driven clips
- [ ] Cinematic camera and observer mode
- [ ] Forge build and dedicated-server validation
- [ ] Mobile-friendly performance profiling
## Visual and world-content pass — 2026-12-16

### Added to the branch
- Eight registered world blocks with original 32x32 textures, blockstate/model/item mappings, and pt-BR/en-US names.
- Four 128x128 first-pass character skins: Goku, Vegeta, Piccolo and Frieza. These are player-UV drafts and require in-game UV verification before being called final.
- Three registered hostile mob types: Red Ribbon Soldier, Frieza Force Scout and Saibaman, with custom 64x64 player-UV textures, spawn eggs, renderer registration and baseline melee AI.
- Creative-tab entries for the custom blocks and spawn eggs.
- The command /chronicle structure kame_house places a first block-built Kame House island structure near the command user.
- Structure, mob and texture catalogues plus the visual direction guide.
- PINOC assets: a private generated anime martial artist character, a Kame House island Gaussian-splat scene, and ten free motion-library clips. These are not native Forge meshes or Minecraft animation clips; do not package them as runtime assets until converted and integrated.
- Blendstra Kame House master model creation is still queued; earlier attempts failed validation and were corrected. Do not mark the Blender model complete until an exact saved result passes inspection.

### Validation
- GitHub Actions Forge CI has been triggered for the new block, mob and structure code. Latest runs are still queued/in progress at this update; no successful JAR is claimed.
- The command-built Kame House and hostile mobs are initial functional implementations, not final world generation or complete faction AI.
- The 128x128 character skins are an initial pass, not final high-detail model-specific texture atlases.


## Estruturas — planejamento arquitetônico v2 — 2026-12-16

- Adicionado `STRUCTURE_LAYOUT.md` com dimensões, áreas reservadas, larguras de ruas, folgas e ordem de produção.
- Adicionado `structure_blueprints_v2.json` com módulos e offsets para Casa do Kame, West City/Cápsula, Kami's Lookout, Torre do Karin, base Red Ribbon, vila Namekuseijin e Templo do Bills.
- Expandida a paleta com os blocos Tijolo de Coral Kame e Tijolo de Pedra Namekuseijin, incluindo registro Forge, blockstates, modelos de bloco/item e traduções pt-BR/en-US. As variantes reutilizam os materiais-base intencionalmente.
- O escopo desta etapa exclui Ki, cabelo, formas e efeitos. Ainda não há alegação de estruturas completas geradas automaticamente: os blueprints são especificações de construção e a Casa do Kame continua sendo o único protótipo de colocação existente.
- CI disparada após os commits dos novos blocos; validar o resultado final antes de declarar compilação aprovada.
