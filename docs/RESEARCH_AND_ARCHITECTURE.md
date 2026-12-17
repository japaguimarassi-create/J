# Arsenal Anomaly — Research & Architecture Foundation

> Status: executable Forge foundation exists under `mods/arsenal-anomaly`. It includes 12 firearm items, four ammunition classes, hitscan, semi/full-auto fire, shotgun pellet rays, spread/recoil and reload; persistent injury, regional trauma, bleeding, shock, incapacitation, fatal exsanguination, medical items and safe player extraction; two armed/armored human faction NPCs with police stabilization; datapack profiles and vengeance mappings; and optional DragonMineZ/Jujutsu Craft profile providers. Dedicated 3D weapon presentation, model-bone anatomy, arrest/transport, deep native power-system integration and canon-specific vengeance eligibility remain unfinished.
> Target baseline: Minecraft Java 1.20.1 / Forge 47.4.26 / Java 17.

## 1. Product definition

A modular combat-and-consequence framework. The base module adds a compact modern weapon set, two human hostile/faction NPC archetypes (Bandit and Police), and a body-region injury system. Optional compatibility modules interpret other mods' entities and power systems without turning every creature into a human or forcing unrelated franchises into one supernatural taxonomy.

**Base-world scope is intentionally narrow:** weapons, injury simulation, Bandit, Police. No structures, generated buildings, new biomes, or world-generation content.

## 2. Repository layout

- `docs/RESEARCH_AND_ARCHITECTURE.md` — this planning document and reference index.
- `assets/reference/weapons/` — future licensed weapon reference images and model studies.
- `assets/reference/humanoids/` — future silhouette, uniform and anatomy references.
- `assets/reference/franchises/jjk/` — JJK visual references; no copied assets by default.
- `assets/reference/franchises/dragon_ball/` — Dragon Ball visual references; no copied assets by default.
- `assets/models/weapons/` — original or properly licensed game-ready weapon models.
- `assets/models/entities/base/` — Bandit and Police models.
- `assets/models/entities/vengeance/` — original vengeance-entity models and variants.
- `assets/textures/` — original textures, atlases, masks and material maps.
- `assets/skins/` — original skin templates and franchise-compatible skin studies.
- `design/weapons/` — weapon roster, animation and balance specifications.
- `design/injury/` — anatomy regions, bleeding curves, incapacitation and recovery rules.
- `design/entities/` — Bandit, Police and vengeance-entity design sheets.
- `design/integrations/` — compatibility contracts for external mods.
- `design/ui/` — HUD, injury indicators, settings and accessibility.
- `research/technical/` — loader, hitbox, animation and compatibility research.

The original design directories remain scaffolded with `.gitkeep`; executable code and resources are isolated under `mods/arsenal-anomaly`.

## 3. Core architecture

### 3.1 Modules

1. **arsenal-core** — implemented foundation: 12 registered firearm archetypes, four ammo categories, magazines, per-round reload consumption, server-side hitscan, semi/full-auto modes, eight/ten-pellet shotguns, weapon-specific spread, movement/trauma/recoil accuracy modifiers, muzzle/impact particles and localized tooltips. Physical projectiles, penetration, bullet drop, custom 3D models, shell animations and original audio remain.
2. **injury-core** — implemented foundation: wound state, blood reserve, bleeding, shock, persistent per-region trauma, left/right limb/hand mapping, leg movement penalties, arm/hand aim penalties, incapacitation restrictions, configurable fatal blood loss, bandage/first-aid treatment, police stabilization, bed recovery and delayed safe player extraction. Model-bone hitboxes, graphical HUD and NPC casualty transport remain.
3. **entity-profile-api** — implemented foundation: neutral profile records, provider hooks, built-in profiles, safe unknown fallback and datapack JSON overrides. Expanded energy, regeneration, taxonomy and death-policy fields remain.
4. **faction-npcs** — two registered human archetypes (Bandit and Police) with original faction skins, spawn eggs, iron/leather faction armor, equipped firearms, ranged hitscan behavior and faction-aware targeting. Police can locate incapacitated players and stabilize them. Arrest, dispatch and casualty transport remain.
5. **vengeance-core** — death-event listener, eligibility rules, template matching, generated visual profiles, spawn placement and lifecycle.
6. **integration-jjk** — a guarded Jujutsu Craft profile provider recognizes configured player/entity patterns. Cursed-energy APIs, reliable sorcerer-vs-cursed-user classification and vengeance outcomes remain.
7. **integration-dragon-ball** — the optional DragonMineZ bridge reads the exposed race/form/Ki/stamina snapshot and currently uses race for profile mapping only. Ki-based mitigation, stamina costs and transformations remain unimplemented. Saiyans and other species retain their own taxonomy.
8. **integration-bridge** — optional adapters for third-party mods. A missing adapter must never crash or rewrite the target entity.

### 3.2 Entity profile contract

Every supported entity resolves to a profile with explicit fields:

- species / taxonomy and humanoid flag;
- supported body regions and region-to-hitbox mapping;
- whether conventional damage applies;
- armor, natural durability and damage multipliers;
- bleeding support and fluid type;
- regeneration mode, rate, delay and resource cost;
- supernatural defense or immunity conditions;
- required countermeasure type (if any);
- death eligibility and post-death transformation policy;
- source mod ID, profile version and confidence.

**Implementation note:** the runtime now supports ordered native `EntityProfileProvider` hooks and datapack profile overrides. The current profile schema covers humanoid anatomy, bleeding support and bleeding resistance; the broader taxonomy, energy, regeneration and death-policy fields remain part of the target contract. Do not classify an entity as human, curse, Saiyan or other species from its texture/name alone. Unknown entities use conservative generic damage handling and never become a franchise-specific vengeance creature automatically.

### 3.3 Compatibility and resource ownership

- The external mod remains the authority for its energy pool and abilities.
- The integration calls the external API/event where available; it must not create a duplicate cursed-energy or Ki counter.
- If the external API is absent, the adapter is disabled with a clear diagnostic. No reflective field mutation or guessed internal names.
- Damage events must be server-authoritative and synchronized to clients.
- Profiles are data-driven and versioned so new integrations do not require changing the injury engine.

## 4. Initial weapon roster — 12 slots

This is a game-content roster, not a real-world construction specification. Exact names, silhouettes, animation sets and balance values are to be finalized in the weapon design sheet.

1. Glock-style semi-automatic pistol — baseline sidearm.
2. Heavy revolver — slower, high-impact sidearm archetype.
3. Compact machine pistol — close-range automatic archetype.
4. Pump-action shotgun — close-range spread archetype.
5. Double-barrel shotgun — two-shot burst archetype.
6. Compact submachine gun — mobile automatic archetype.
7. Tactical submachine gun — controllable automatic archetype.
8. AK-pattern assault rifle — baseline rifle archetype.
9. Modern modular assault rifle — configurable rifle archetype.
10. Battle rifle — heavier precision archetype.
11. Bolt-action sniper rifle — deliberate long-range archetype.
12. Light machine gun — sustained-fire archetype.

Each weapon needs: first/third-person model, held-item transform, reload/fire/inspect animations, sound set, muzzle effect, shell or casing policy, icon, rarity, configuration entry and accessibility settings. Keep all values fictionalized and tuned for Minecraft gameplay.

## 5. Injury simulation

### 5.1 Region model

Initial regions: head, face, neck, nape, chest, heart-zone, abdomen, back, pelvis, left/right upper arm, forearm, hand, thigh, lower leg and foot. The heart-zone is a gameplay hit region inside the chest, not a claim of medical anatomical precision.

The hit resolver should use model-aligned sub-hitboxes where available. A fallback coarse hitbox must be clearly marked as approximate. Avoid relying on the vanilla entity's single bounding box for every body part.

### 5.2 Wound state

Track per entity:
- current blood reserve (normalized 0–100 for the HUD);
- accumulated trauma scores by body region, including distinct left/right arms, hands, thighs, legs and feet;
- bleeding intensity and wound severity;
- shock / consciousness state;
- stabilization status;
- species-specific fluid and regeneration behavior.

The current implementation persists regional trauma scores independently in entity NBT. Severe leg trauma applies movement slowdown; arm/hand trauma increases firearm spread. Bandages and first-aid kits reduce accumulated trauma, while full bed recovery clears the regional wound ledger. Hit-region assignment is still a geometric approximation from impact height and lateral position, not a model-bone hitbox.

Bleeding should be a continuous server-side simulation with configurable curves, not a hard-coded instant kill. Region risk, weapon archetype, armor, species profile and regeneration all contribute. Critical regions may cause rapid incapacitation in the fictional ruleset, with clear server config controls.

### 5.3 Incapacitation and recovery

At severe blood loss or shock, transition to an incapacitated state. Recovery options include medical supplies, police stabilization and configurable bed interaction. Blood reaching zero can cause death when enabled. A delayed player extraction system searches a saved respawn location and then the world spawn, checking only loaded chunks, solid dry ground, collision, world border and nearby monsters. It retries safely rather than forcing a dangerous teleport. NPC casualty extraction and transport remain planned.

NPCs may enter a downed state and be stabilized, rescued or removed according to faction and world rules.

### 5.4 Counterplay and clarity

A configurable action-bar indicator now reports blood reserve, bleeding rate, shock, total regional trauma and consciousness while a player is injured; English and Brazilian Portuguese strings are present. Medical and firearm feedback messages are localized. Full graphical HUD, custom wound audio, reduced-effects palettes and screen-shake controls remain planned.

## 6. Supernatural interaction rules

### 6.1 Jujutsu Kaisen

- A curse profile may ignore or greatly resist ordinary physical damage according to its configured canon/gameplay tier.
- Cursed-energy infusion is an adapter-defined damage channel, not a generic enchantment that bypasses every immunity.
- Reversed cursed energy is a separate interaction with its own target compatibility and cost policy; it must not be treated as universally stronger damage.
- The energy cost is read from the installed JJK mod's own counter/API. No second CE meter is introduced.
- Sorcerers and cursed users are separate classifications. Killing an eligible one may trigger the vengeance system; ordinary humans and curses do not automatically share that outcome.

### 6.2 Dragon Ball and other settings

- Dragon Ball entities are not curses. Ki is not cursed energy.
- Ki reinforcement, durability, regeneration, android physiology and species traits are handled by the DB adapter.
- A Saiyan defeated by a weapon remains a Dragon Ball entity; it does not become a curse.
- Future adapters follow the same rule: preserve each setting's own taxonomy, energy, resurrection and transformation logic.

## 7. Vengeance-entity generation

### 7.1 Eligibility pipeline

1. Receive a confirmed server-side death event.
2. Resolve the entity's registered profile and source integration.
3. Check whether the entity is a qualifying sorcerer/cursed user (or a future integration's explicitly defined equivalent).
4. Check world rules, duplicate prevention, cooldown and configuration.
5. Search for a registered canonical vengeance template.
6. If found, spawn that template at the death position, subject to safe placement and collision checks.
7. If not found, create a generated profile from approved visual/behavior traits declared by the adapter.
8. Persist lineage, source entity ID, generation seed and profile version.

### 7.2 Canonical and generated outcomes

- **Canonical template:** e.g. Naoya's cursed-spirit form, when the JJK integration explicitly maps the deceased character to it.
- **Generated template:** only when no canonical mapping exists. The adapter supplies silhouette, anatomy, palette, movement family, abilities and behavior tags. The generator composes from approved parts; it does not invent arbitrary powers from a name string.
- **No valid profile:** no transformation. Log the reason and retain the normal death result.

Examples for design exploration only:
- Kenjaku-inspired: semi-humanoid cursed spirit with an oversized exposed-brain silhouette.
- Gojo-inspired: humanoid spirit with six-eye motif and blue/red/purple visual accents.
- Sukuna-inspired: distorted Heian-inspired multi-limbed silhouette with extra mouths/eyes.

These are distinct design families, not one generic monster reskin. Each requires original geometry, texture work, animation and a documented ability budget.


### 7.3 Current runtime boundary

The Forge foundation now supports explicit datapack mappings from one exact registered living-entity ID to one replacement living-entity ID. The mapping listener reloads `data/<namespace>/vengeance_profiles/*.json`; the server death handler preserves the source custom name, prevents recursive transformations, and searches collision-free, dry, solid-ground positions in already-loaded nearby chunks. `vengeanceEnabled` is a server-side kill switch.

This is the execution mechanism only. The current Jujutsu Craft provider does not yet expose or validate cursed-energy state, techniques, whether the deceased was a sorcerer versus cursed user, or the character-specific canonical vengeance condition. No Naoya or other JJK default mapping is included until the exact entity IDs and eligibility rules are verified. Generated visual/behavior profiles, lineage persistence, ability budgets and canonical template assets remain future work.

## 8. Base NPC scope

### Bandit
- Human profile; ordinary injury and bleeding.
- Hostile faction; simple patrol, alert, pursuit, cover-seeking and surrender/retreat states.
- Uses only the base weapon roster and configured loadouts.

### Police
- Human profile; ordinary injury and bleeding.
- Law-enforcement faction; currently targets hostile opposing-faction NPCs and can search for and stabilize incapacitated nearby players.
- Patrol investigation, warning, pursuit dispatch, backup calls, arrest and reputation systems remain planned.
- No police stations, vehicles, buildings or world structures in the initial scope.

Both NPCs need original models, skins, animations, sounds, spawn rules and server-authoritative AI. Their behavior must not depend on a generated city or biome.

## 9. Technical direction to validate before implementation

- Confirm exact Minecraft version and loader before choosing APIs.
- Forge 1.20.1 is the provisional baseline because it matches the existing project direction; do not mix Forge/Fabric/NeoForge APIs.
- Evaluate GeckoLib for animated entity/item models and Blockbench for authoring/export.
- Evaluate multipart hitbox libraries only after testing version, loader, license and server behavior. Keep a native fallback.
- Use entity capabilities or a similarly version-appropriate data attachment system for persistent injury/profile state.
- Use datapack/config-driven profiles where practical.
- Keep all authoritative combat, wound and transformation decisions on the logical server.

## 10. Reference library

These are research references, not automatic permission to redistribute or bundle their files. Before importing any model, texture, skin or image, record creator, exact license, attribution text, source URL, modification status and proof of permission. Prefer original assets. Do not bundle non-commercial assets in a public mod without permission.

### Weapon model studies
- [Glock 17 — Sketchfab, CC BY](https://sketchfab.com/3d-models/glock-17-ccf58223a7804de8b15d1d35b7d0b587) — useful low-poly silhouette study; attribution required.
- [G-17 — Sketchfab, CC BY](https://sketchfab.com/3d-models/g-17-8adefccafa38421db5c54fc69d614160) — alternate pistol proportions; attribution required.
- [AK-47 modular game-ready — Sketchfab, CC BY](https://sketchfab.com/3d-models/ak-47-assault-rifle-game-ready-low-poly-924c359e9d7648049664cb93d896e40a) — separated parts and animation hierarchy; attribution required.
- [AK-47 — Sketchfab, CC BY-NC](https://sketchfab.com/3d-models/ak-47-384565b1779c450b90397232163e4e6d) — reference only; non-commercial license, do not bundle in commercial distribution.

### JJK models and visual direction
- [Naoya Zenin — Curse Form, Sketchfab, CC BY](https://sketchfab.com/3d-models/naoya-zenin-curse-form-909e5bd1f02f4fb085566bb928120308) — direct cursed-form silhouette reference; attribution required.
- [Kenjaku brain form — Cults3D](https://cults3d.com/en/3d-model/game/kenjaku-brain-original-form-jujutsu-kaisen) — visual reference only; check paid-use and creator terms before any reuse.
- [Jujutsu Kaisen: Cursed Awakening](https://www.curseforge.com/minecraft/mc-mods/cursed-awakening) — study entity taxonomy, spirit variety, boss presentation and technique-specific behavior; do not copy assets or code.
- [Cursed Awakening source repository](https://github.com/Megambit-mc/cursed-awakening) — architecture and documentation study; inspect its license before reusing anything.

### Dragon Ball models, skins and visual references
- [Dragon Block C Reimagined resource pack](https://modrinth.com/resourcepack/dbc-reimagined) — race model and transformation texture reference.
- [Dragon Block C custom models — JinGames](https://main.jingames.net/forums/topic/dbc-custom-models/) — community model examples; creator explicitly requires credit and restricts edits, so request permission before modifying or redistributing.
- [Dragon Block: Tenkaichi](https://www.curseforge.com/minecraft/mc-mods/dragon-block-tenkaichi) — study character creator, race-specific anatomy, hair and skin layering. No asset reuse implied.
- [Dragon Block: Tenkaichi source](https://github.com/jojogamerCt/dragon-block-tenkaichi) — reference for modular character presentation; inspect license before reuse.

### Modeling, animation and modding technology
- [Blockbench](https://www.blockbench.net/) — primary candidate for low-poly Minecraft-compatible models, UVs, rigs and animation authoring.
- [GeckoLib](https://www.geckolib.org/) — animated models for entities, armor, items and blocks; validate exact 1.20.1 Forge build.
- [GeckoLib 4.2 Forge setup](https://www.geckolib.org/guides/geckolib-4-2-forge/) — model/texture/animation resource mapping and troubleshooting.
- [GeckoLib 4.7 for Forge 1.20.1](https://modrinth.com/mod/geckolib/version/LwI6czff) — version-specific compatibility reference.
- [CustomHitboxLib](https://modrinth.com/project/customhitboxlib) — multipart hitbox option for Forge 1.20.1; evaluate before adopting.
- [Forge Capabilities documentation](https://docs.minecraftforge.net/en/1.20.x/datastorage/capabilities/) — candidate persistence/extension mechanism for entity state.
- [Forge documentation](https://docs.minecraftforge.net/) — official loader/API reference.

## 11. Open decisions before code

1. Confirm Minecraft version and loader (provisional: 1.20.1 Forge).
2. Confirm first-person weapon presentation: full 3D arms, standard hand model, or both.
3. Define whether blood reserve is a player-only HUD value or a shared stat for all supported living entities.
4. Define whether the safe recovery relocation is optional per world/server.
5. Select the first external JJK mod to support and inspect its public API/license.
6. Decide whether the first release ships only original assets or includes explicitly licensed third-party assets with attribution.
7. Approve the exact 12 weapon identities and visual style before modeling.

## 12. Initial milestones

- M0 — planning scaffold and source/license ledger.
- M1 — weapon and NPC visual prototypes.
- M2 — profile API and hit-region prototype on test entities.
- M3 — bleeding, downed state and safe recovery.
- M4 — two base NPC archetypes.
- M5 — JJK adapter and one canonical vengeance outcome.
- M6 — generated vengeance profile pipeline.
- M7 — Dragon Ball adapter and cross-mod regression tests.

M1 foundation has started. The current implementation status is tracked in `mods/arsenal-anomaly/README.md` and `docs/superpowers/plans/2026-12-16-arsenal-anomaly-foundation.md`.


## 13. Universal compatibility framework — expanded design

The project is intended to support **any action/combat-oriented mod family**: anime, manga, cartoons, superhero settings, fantasy, sci-fi, monsters, martial arts, RPG combat, firearms, magic, and original creature mods. "Universal" describes the stable integration contract and fallback behavior; it does not mean the mod can safely infer every custom mechanic from an arbitrary jar file. Deep compatibility is supplied by a small adapter, a public API exposed by the other mod, or a declarative profile.

### 13.1 Three compatibility levels

- **Level A — automatic generic support:** discover living entities, receive damage/death events, read normal attributes/equipment where exposed, apply generic injury state when the entity permits it, and avoid changing unknown abilities. No franchise assumptions.
- **Level B — declarative profile:** a datapack or JSON profile describes species, anatomy mapping, damage channels, regeneration flags, blood/fluid behavior, resistance tags, and death policy. Suitable for mods whose entities use ordinary Minecraft damage and attributes.
- **Level C — native adapter:** a dedicated integration uses the target mod's supported API/events to read or spend Ki, mana, chakra, cursed energy, stamina, rage, transformations, barriers, armor forms, resurrection, or other custom mechanics. Required when special combat rules must be respected.

An integration may combine levels. If a mod is absent, its adapter must not load. If its API version is unsupported, disable only that adapter and report the reason.

### 13.2 Universal entity taxonomy

Do not impose one shared supernatural category. Profiles use neutral tags and optional setting-specific taxonomies:

- biological: human, animal, alien, mutant, cyborg, android, plant-like;
- supernatural: spirit, ghost, demon, curse, undead, deity, summoned entity;
- constructed: robot, golem, machine, artificial life;
- combat role: fighter, civilian, boss, minion, summon, companion, neutral creature;
- body plan: biped, quadruped, serpentine, winged, amorphous, multipart, non-humanoid.

These are descriptive tags, not automatic lore conclusions. A mod adapter may define its own taxonomy and map it to the neutral profile only where behavior is genuinely shared.

### 13.3 Universal damage-channel vocabulary

The core understands named channels without assuming they exist in every setting:

- physical / projectile / impact;
- fire / cold / electric / sonic / chemical / energy;
- magic / holy / shadow / spiritual;
- Ki / chakra / cursed energy / mana / aura / psionic;
- healing / regeneration / anti-regeneration / sealing.

The core does not invent an energy meter. Each adapter declares whether a channel exists, how the target receives it, and which external resource owner authorizes or pays for it. Unknown channels are rejected safely rather than converted into generic damage.

### 13.4 Adapter lifecycle

1. Detect the target mod by stable mod ID and compatible version range.
2. Verify the target API class or integration contract without hard-linking absent classes.
3. Register entity profile providers and damage-channel bridges.
4. Register optional UI labels and configuration defaults.
5. Subscribe to supported combat, transformation, healing and death events.
6. Run compatibility self-tests in development and emit a concise status report.
7. On shutdown/unload, release adapter-owned registrations and cached references.

Adapters must be isolated: a failure in one anime integration cannot disable weapons, injury simulation, NPCs or other adapters.

### 13.5 Adapter manifest

Each integration declares:
- adapter ID, display name, target mod IDs and tested versions;
- loader and Minecraft compatibility;
- API strategy and optional dependencies;
- entity profile providers;
- supported damage and energy channels;
- read-only resource queries and authorized resource spending operations;
- transformation, resurrection and death hooks;
- optional canonical vengeance mappings;
- limitations, test coverage and attribution/license notes.

### 13.6 Declarative profile format

Use versioned JSON/datapack definitions for entities that do not require custom API calls. Profiles should support inheritance and tags, but reject unknown fields and invalid ranges. Every profile includes an explicit source and priority. Resolution order: native adapter > server-authorized datapack override > bundled generic profile > safe unknown-entity fallback. Server configuration may disable external overrides.

### 13.7 Weapon compatibility

The 12 base weapons remain usable against ordinary targets. Other mods may expose custom armor, shields, barriers, dodging, projectile immunity, parrying or damage caps. The integration layer asks the target's public damage interface to resolve the hit; it must not bypass the target mod's defense logic by directly editing health. Weapon effects can be mapped to channels by server configuration or adapter rules.

### 13.8 Anatomy and hit-region fallback

The core supports a common body-region vocabulary, but does not assume every entity has a human skeleton. Each profile maps available model bones or hitboxes to supported regions. Non-humanoids can define head/core/limb/tail/wings or custom regions. If no reliable map exists, use a single generic impact region and disable critical-region multipliers. Never guess a heart or neck hitbox from an arbitrary model.

### 13.9 Regeneration, immortality and resurrection

These are separate properties:
- regeneration repairs damage over time;
- healing consumes an external ability/resource;
- immortality prevents a defined death condition;
- resurrection restores an entity after death;
- transformation replaces or changes an entity form.

The adapter defines order and priority. The core must not treat a resurrection trigger as a vengeance-eligible death unless the target integration explicitly confirms a final death. Regeneration may close wounds, reduce bleeding or restore health according to the profile, without silently overriding the target mod's own system.

### 13.10 Vengeance system as an extensible consequence pipeline

Vengeance is one possible post-death rule, not a global conversion rule. Each setting adapter declares:
- eligible source categories and exclusions;
- whether the transformation is lore-valid for that setting;
- canonical outcomes and exact matching conditions;
- generated visual/behavior archetypes allowed for that setting;
- retained memories, abilities, energy type and faction relations;
- whether the original entity is replaced, respawned, or remains dead.

For non-JJK settings, adapters can define different consequences: spirit, revenant, corrupted fighter, summoned echo, clone, cybernetic reconstruction, or no transformation. The system never turns Goku into a curse merely because he died.

### 13.11 Cross-mod conflict policy

- Never assume load order solves compatibility.
- Never mutate another mod's private fields or overwrite its registries.
- Avoid direct dependencies from the core to individual anime mods.
- Resolve duplicate profile claims using explicit priority and log conflicts.
- Use stable entity IDs and server-side validation.
- Keep optional integrations in separate source sets/modules or guarded packages.
- Add regression tests for each supported mod combination and for the absence of each optional mod.

### 13.12 Compatibility matrix

| Mod feature | Generic level | Native adapter needed |
|---|---|---|
| Standard living entity and health | A | No |
| Custom anatomy / non-human hit zones | B | Sometimes |
| Standard armor and attributes | A | No |
| Custom barrier or damage immunity | B | Yes if private/custom logic |
| Ki, chakra, mana, cursed energy counters | No spending by core | Yes |
| Transformation and form-specific stats | B | Yes for custom transitions |
| Regeneration using ordinary health | A/B | Yes if proprietary |
| Resurrection / soul return | No assumption | Yes |
| Canonical vengeance transformation | No assumption | Yes |
| Custom projectile/parry system | Limited generic events | Yes for full fidelity |

### 13.13 Planned integration families

The compatibility catalogue is open-ended and organized by mechanics rather than only franchise names:

- anime and manga combat;
- cartoons and animated series;
- superheroes and comic-book settings;
- fantasy magic, monsters and mythologies;
- sci-fi, aliens, robots and power armor;
- martial arts, sword combat and tournament systems;
- RPG classes, skills, status effects and bosses;
- creature, dinosaur and monster ecosystems;
- custom energy, aura, stamina and transformation systems.

Each family gets examples and test targets after the exact mod list is selected. The architecture itself is franchise-neutral.


## 14. Revised project milestones

- M0 — planning scaffold, repository layout and source/license ledger. **Complete.**
- M0.5 — universal compatibility contract, profile schema, provider hooks and datapack reload. **Implemented at foundation level.**
- M1.0 — isolated Forge workspace, 12 firearms, four ammunition types, original item icons, hitscan, semi/full-auto fire, shotgun pellet rays, recoil/spread handling and magazine reload. **Implemented at gameplay-foundation level; 3D assets/animations/projectile physics remain.**
- M2 — profile API, coarse left/right hit-region resolution and persistent regional trauma. **Foundation implemented; detailed model-aligned hitboxes remain.**
- M3 — bleeding, incapacitation and recovery. **Bleeding/shock/knockdown, fatal blood loss, regional trauma penalties, medical items, police stabilization, bed recovery and delayed safe player extraction implemented.**
- M4 — two base NPC archetypes. **Bandit and Police with skins, faction armor, equipped firearms, ranged combat and police stabilization implemented; arrest and casualty transport remain.**
- M5 — JJK adapter. **Initial Jujutsu Craft profile provider implemented; cursed-energy mechanics and canon eligibility remain. Generic exact-ID datapack vengeance mappings are implemented, but no JJK mapping is bundled.**
- M6 — generated/canonical vengeance pipeline. **A generic datapack source-to-replacement engine is implemented with safe placement and recursion prevention; automatic eligibility, canon templates, generated forms, lineage and abilities remain.**
- M7 — Dragon Ball adapter. **Initial DragonMineZ reflection bridge and race-profile mapping implemented; Ki/transform mechanics remain.**
- M8 — compatibility test matrix and in-game multiplayer validation. **Partially outstanding.**

The latest verified Forge CI build (0ac66828fe0be43f9937c33e2bf272b534ac51de, Actions run 49954598534) passed before the current medical/rescue/exsanguination changes. These newer changes have not yet received a CI result. The project remains unmerged and isolated on mod/arsenal-anomaly-foundation.
