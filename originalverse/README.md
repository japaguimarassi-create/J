# OriginalVerse — Beta 0.0.1

Minecraft Java 1.20.1 · Forge 47.4.28 recommended · Java 17.

OriginalVerse is an original fantasy/action sandbox mod built around species, lineages, hybrid ancestry, classes, professions, independent energy disciplines, talents, mutations, awakenings, equipment and world regions. Inspirations are conceptual only: no other gameplay mod is a dependency and no third-party mod assets are bundled.

## Beta foundation

- 48 registered blocks and 24 registered items, with a dedicated creative tab.
- 18 species and lineage definitions.
- 13 independent energy disciplines, 32 classes and 24 professions.
- 18 compatible hybrid pairs, each with four phenotype variants.
- 320 generated PNGs: 48 block textures, 24 item icons, 72 base-species skins, 72 hybrid skins, 80 NPC skins and 24 creature textures.
- Expanded design catalogs: 24 talents, 20 mutations, 16 awakenings, 24 creature archetypes, 18 world regions, 20 equipment families and 18 combat styles.
- Persistent player profile with species/lineage selection, hybrid ancestry, phenotype, class and profession.
- Server-authoritative combat: basic hit combos, Technique I, Technique II, guard, dash, energy/stamina resources and combat HUD.
- 20 NPC archetypes with dialogue, training, contracts, trade, healing, guidance and trial interactions.
- 24 hostile creature archetypes with melee AI, individual IDs/textures, size-based stats, signature hit effects and boss wind-up attacks.
- Server-validated commands, active base attribute modifiers and runtime hybrid compatibility checks.
- English and Brazilian Portuguese names; a shared asset generator keeps the standalone pack and mod assets aligned.

## Character commands

- `/originalverse catalog`
- `/originalverse profile`
- `/originalverse choose <species_id> <lineage_slot>`
- `/originalverse hybrid <primary_id> <primary_slot> <secondary_id> <secondary_slot> <phenotype>`
- `/originalverse class <class_id>`
- `/originalverse profession <profession_id>`
- `/originalverse clear`

The profile is stored in player persistent NBT and copied on player replacement. Pure and hybrid ancestry choices are validated against the project catalogs. Classes and professions are separate from ancestry.

This is a first playable gameplay slice, not the final combat design. Species vitality/agility and selected class roles now affect base health, movement, damage or armor. Combat uses a shared energy reserve and stamina pool; the thirteen disciplines do not yet have separate runtime economies. Player skin auto-rendering and profile client synchronization are still pending. Unique creature models, deeper enemy behaviors, quest chains, transformations, weapon hitboxes and balance remain future milestones.

## Build

Requirements: 64-bit JDK 17, Gradle 8.8, Python 3.11+ and Pillow.

Run `python -m pip install -r tools/requirements.txt`, then `python -m unittest discover -s tools/tests -v`, then `gradle build`.

The standalone pack is generated at `build/distributions/OriginalVerse-Resource-Pack-0.0.1.zip`. The mod jar is generated under `build/libs`.

## Install

Use a Forge 1.20.1 profile and put the generated jar in the mods folder. The external resource pack is optional because matching block, item and player textures are embedded in the jar. NPC and hostile creature entities are included in the beta, using shared base models with archetype-specific skins and stats.

See `BETA_STATUS.md`, `docs/VARIETY_AND_CONTENT_RULES.md`, `docs/PLAYER_PROFILE_RUNTIME.md` and `data/catalogs/EXPANSION_GUIDE.md`.


## Interface de personagem (correção de beta)

A seleção visual de personagem é aberta pela tecla **K** durante o jogo. A tela permite escolher espécie, linhagem, origem pura/híbrida, segunda espécie e linhagem, fenótipo híbrido, classe e profissão. O botão **Salvar personagem** envia as escolhas ao servidor usando os comandos de perfil do mod.

A tecla **J** alterna o indicador compacto do OriginalVerse. Ambas as teclas aparecem em **Opções → Controles → OriginalVerse** e podem ser remapeadas.

Esta interface é a primeira camada jogável de criação de personagem. Ela ainda não inclui preview 3D de skin, combate, transformações nem sincronização de HUD com atributos em tempo real.


## Resource pack art direction — Living Realms

The resource pack now uses a material-aware pixel-art pass rather than a shared speckle pattern. Each block family has its own surface grammar: ember fractures and cooled crust, faceted crystal and glass, living root and spore veins, tide strata and coral pores, brushed metal plates and rivets, rune geometry, porous bone and carved wood grain. Pixel highlights and dark bevels create readable relief at Minecraft scale.

Item icons use silhouettes tailored to their purpose: crystals and shards, forged ingots, glass vials, tuning tools, organic seeds and engraved seals. Character skins receive layered hair, face markings, textile weave, shoulder guards, trim, insignia, belts, boots and four visibly different style treatments per lineage or hybrid pairing. The pack includes a dedicated 128×128 icon.

Visual validation checks palette richness, non-flat surfaces, icon dimensions and unique block artwork. These checks supplement the existing path, count and dimension contracts.


### Animated material accents

Seven signature blocks use subtle four-frame animations: ember glass, prism clusters, spirit moss, fungal growth, abyssal vents, resonant stone and rune-seal stone. Four item icons receive restrained animated glints. The vertical PNG frame stacks use Minecraft `.png.mcmeta` metadata and are embedded both in the resource pack and mod assets.


## Combat controls

The vanilla left mouse button remains the basic melee attack. Successful hits build a short combo chain; selected class roles and combo count slightly scale server-calculated damage.

- **R** — Technique I: short-range strike against up to three visible nearby targets; costs 16 energy; 18-tick cooldown.
- **F** — Technique II: forward energy wave against up to four visible targets; costs 34 energy; 75-tick cooldown.
- **C** — Guard: toggle a frontal guard for up to 6 seconds; drains stamina while active.
- **X** — Dash: directional evade; costs 22 stamina; 30-tick cooldown.
- **K** — character screen; **J** — toggle HUD.

The compact HUD includes touch-friendly action tiles. Remap all controls in Options → Controls → OriginalVerse.

## NPCs and enemies

Right-click an OriginalVerse NPC to open its action menu. Mentors offer training, quest NPCs issue a three-creature hunt contract, traders exchange emeralds for a lineage token, healers restore health for emeralds, guides explain controls, and trial NPCs summon a Void Sentinel.

Administrators can spawn archetypes using:
- \`/originalverse spawn npc <archetype_id>\`
- \`/originalverse spawn creature <creature_id>\`

The 24 creature definitions are loaded from \`data/catalogs/creatures.json\`. This beta uses an extensible shared humanoid rig with distinct textures, names, size/health/damage profiles, selected signature effects and a telegraphed area attack for boss-sized archetypes. It does not yet include 24 bespoke 3D models or natural biome/structure spawning.

Combat requests contain only action IDs; the server validates resource costs, cooldowns, targets, damage and knockback. NPC interaction packets are validated against entity type, distance, loaded chunk and role permissions before any service is performed.


## Estruturas físicas — beta

A beta inclui quatro estruturas construídas no mundo, com blocos e entidades reais:
- \`frontier_outpost\`: posto de madeira/pedra, guarda de fronteira e rune scholar.
- \`mycelial_nest\`: ninho de deepslate, magma, shroomlights e três criaturas hostis.
- \`void_arena\`: arena de blackstone/obsidiana com Void Sentinel.
- \`lumen_shrine\`: santuário de quartzo/sea lantern com Spirit Medic.

Veja \`/originalverse structures\` para a lista. Administradores usam \`/originalverse structure <id>\`; a construção aparece alguns blocos à frente do jogador. O comando verifica limite do mundo, altura e chunks carregados antes de construir.

Essas quatro plantas são construídas por comando nesta beta. Ainda não são estruturas distribuídas naturalmente no worldgen; isso exigirá StructureSets/Jigsaw ou um sistema de geração de estruturas específico.


## GeckoLib 4 — Java Edition animated models

OriginalVerse targets Minecraft **Java Edition 1.20.1**, Forge 47.4.28 and Java 17. GeckoLib **4.8.6 for Forge 1.20.1** is a required runtime dependency and is also declared in Gradle for compilation.

The asset generator writes original `.geo.json` models and `.animation.json` files into the mod resources and the resource-pack archive. The GeoJSON files use GeckoLib's supported model interchange format; this is a Java Forge mod, not a Bedrock addon.

The first animated model set includes 12 creature families and six NPC role rigs. The HD pack scales entity textures and synchronizes their UV coordinates in the matching geo models. The player avatar still needs its own phenotype-aware renderer; selected player skins are currently prepared assets, not yet automatically applied to the live player model.
