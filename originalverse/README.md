# OriginalVerse — Beta 0.0.1

Minecraft Java 1.20.1 · Forge 47.4.28 · Java 17.

OriginalVerse is an original fantasy/action sandbox RPG built around species, lineages, hybrid ancestry, classes, professions, energy disciplines, talents, mutations, awakenings, equipment, creatures and world regions. External projects are visual and technical references only; no other gameplay mod is a dependency and no third-party mod assets are bundled.

## Beta foundation

- 48 registered blocks and 24 registered items, with a dedicated creative tab.
- 18 species and lineage definitions.
- 13 energy disciplines, 32 classes and 24 professions.
- 18 compatible hybrid pairs, each with four phenotype variants.
- 320 generated PNGs: 48 block textures, 24 item icons, 72 base-species skins, 72 hybrid skins, 80 NPC skins and 24 creature textures.
- NPC and creature textures use original 128×128 UV atlases; player and hybrid skins retain their existing 64×64 layout.
- Expanded design catalogs: 24 talents, 20 mutations, 16 awakenings, 24 creature archetypes, 18 world regions, 20 equipment families and 18 combat styles.
- Persistent player profile with species/lineage selection, hybrid ancestry, phenotype, class and profession.
- Server-authoritative combat: basic hit combos, Technique I, Technique II, guard, dash, energy/stamina resources and combat HUD.
- 20 NPC archetypes with dialogue, training, contracts, trade, healing, guidance and trial interactions.
- 24 hostile creature archetypes with individual IDs, textures, size-based stats, signature hit effects and boss wind-up attacks.
- Original hierarchical 3D NPC and creature rigs with archetype-specific visible geometry, appendages and movement animation.
- Server-validated commands, active base attribute modifiers and runtime hybrid compatibility checks.
- English and Brazilian Portuguese localization; a shared asset pipeline keeps the standalone pack and embedded mod resources aligned.

## Visual direction

OriginalVerse uses an original high-detail texture direction informed by the production approaches of HD fantasy/anime Minecraft packs: richer UV atlases, material-specific surface language, readable highlights and shadows, distinctive silhouettes, and animation-ready geometry. The result is not a port of DMZ or JujutsuCraft and does not contain their assets.

The current visual milestone replaces the generic zombie and player NPC renderers with custom Java model layers. NPC and creature archetypes share extensible base rigs but selectively show different geometry such as horns, wings, tails, shells, fins, spore caps, robes, mantles, armor shoulders, crowns, aprons and satchels. This is a geometry improvement, not merely a texture replacement.

This does not yet mean that all 24 creatures have completely separate bespoke skeletal rigs, that player skins are automatically rendered on the player entity, or that every race has a unique player body. Those are separate milestones.

See docs/VISUAL_ATLAS_AND_MODELS.md for the model and atlas contract.

## Character commands

- /originalverse catalog
- /originalverse profile
- /originalverse choose <species_id> <lineage_slot>
- /originalverse hybrid <primary_id> <primary_slot> <secondary_id> <secondary_slot> <phenotype>
- /originalverse class <class_id>
- /originalverse profession <profession_id>
- /originalverse clear

The profile is stored in player persistent NBT and copied on player replacement. Pure and hybrid ancestry choices are validated against the project catalogs. Classes and professions are separate from ancestry.

This remains a beta gameplay slice. Species vitality/agility and selected class roles affect base health, movement, damage or armor. Combat currently uses a shared energy reserve and stamina pool; the thirteen disciplines do not yet have separate runtime economies. Player skin auto-rendering and full client-side profile synchronization are still pending.

## Combat controls

The vanilla left mouse button remains the basic melee attack. Successful hits build a short combo chain; selected class roles and combo count slightly scale server-calculated damage.

- **R** — Technique I: short-range strike against up to three visible nearby targets; costs 16 energy; 18-tick cooldown.
- **F** — Technique II: forward energy wave against up to four visible targets; costs 34 energy; 75-tick cooldown.
- **C** — Guard: toggle a frontal guard for up to 6 seconds; drains stamina while active.
- **X** — Dash: directional evade; costs 22 stamina; 30-tick cooldown.
- **K** — character screen; **J** — toggle HUD.

The compact HUD includes touch-friendly action tiles. Remap controls in Options → Controls → OriginalVerse.

## NPCs, creatures and structures

Right-click an OriginalVerse NPC to open its action menu. Mentors offer training, quest NPCs issue a three-creature hunt contract, traders exchange emeralds for a lineage token, healers restore health for emeralds, guides explain controls, and trial NPCs summon a Void Sentinel.

Administrators can spawn archetypes using:

- /originalverse spawn npc <archetype_id>
- /originalverse spawn creature <creature_id>

The 24 creature definitions are loaded from data/catalogs/creatures.json. Each creature has an ID, texture, size profile, selected signature effects and a boss telegraph where applicable. Their current geometry is selected from an extensible custom rig; it is not 24 independent skeletons.

Four physical structure blueprints can be listed with /originalverse structures and built by operators with /originalverse structure <id>: Frontier Outpost, Mycelial Nest, Void Arena and Lumen Shrine. These are command-built structures in this beta, not natural world generation.

## Resource pack generation

Requirements: 64-bit JDK 17, Gradle 8.8, Python 3.11+ and Pillow.

From the originalverse/ directory:

1. python -m pip install -r tools/requirements.txt
2. python -m unittest discover -s tools/tests -v
3. gradle --no-daemon clean build

Gradle first generates the base pack, then applies the 128×128 NPC/creature UV atlas pass, embeds matching textures in the JAR and rebuilds the standalone archive.

Artifacts:
- Mod JAR: build/libs/
- Standalone resource pack: build/distributions/OriginalVerse-Resource-Pack-0.0.1.zip
- Combined beta outputs: build/beta-artifacts/

Install the JAR in the mods folder of a Forge 1.20.1 profile. The external resource pack can be installed separately from Options → Resource Packs. Matching NPC and creature textures are also embedded in the JAR.

## Verification limits

Automated tests validate resource counts, dimensions, atlas generation, unique NPC/creature images, catalog consistency, packaging and model source presence. Forge compilation validates Java/API compatibility. Neither process proves in-game balance, rendering quality on every GPU, multiplayer behavior, or a complete end-to-end gameplay loop. Those require launching the game and testing in a real client/server session.
