# Arsenal Anomaly — Research & Architecture Foundation

> Status: planning-only scaffold. No Java, assets, binaries, generated models or gameplay code are included in this branch.
> Target baseline: Minecraft Java 1.20.1 / Forge, pending confirmation before implementation.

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

Directories are scaffolded with `.gitkeep`; implementation is deliberately deferred.

## 3. Core architecture

### 3.1 Modules

1. **arsenal-core** — item definitions, firing modes, ammunition abstraction, reload state, recoil presentation, weapon durability and networking.
2. **injury-core** — hit-region resolution, wound state, bleeding severity, pain/shock, incapacitation, stabilization and recovery.
3. **entity-profile-api** — neutral interface through which an entity or another mod declares anatomy, damage response, regeneration, energy defenses and special death rules.
4. **faction-npcs** — exactly two initial human NPC archetypes: Bandit and Police. Their AI, equipment and faction reactions remain separate from franchise integrations.
5. **vengeance-core** — death-event listener, eligibility rules, template matching, generated visual profiles, spawn placement and lifecycle.
6. **integration-jjk** — JJK-specific profiles, cursed-energy compatibility, sorcerer/cursed-user classification and vengeance outcomes.
7. **integration-dragon-ball** — DB-specific profiles and Ki interactions. Saiyans, Namekians, androids, Majins and other species retain their own biology and rules.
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

**Important:** do not classify an entity as human, curse, Saiyan or other species from its texture/name alone. Prefer explicit integration metadata. Unknown entities use conservative generic damage handling and never become a franchise-specific vengeance creature automatically.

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
- active wounds by region;
- bleeding intensity and wound severity;
- shock / consciousness state;
- stabilization status;
- species-specific fluid and regeneration behavior.

Bleeding should be a continuous server-side simulation with configurable curves, not a hard-coded instant kill. Region risk, weapon archetype, armor, species profile and regeneration all contribute. Critical regions may cause rapid incapacitation in the fictional ruleset, with clear server config controls.

### 5.3 Incapacitation and recovery

At severe blood loss or shock, transition to an incapacitated state. For the player, offer a configurable recovery flow: safe-bed relocation when a valid bed exists, otherwise a protected recovery point away from hostile mobs. Never silently teleport a player into unloaded or dangerous terrain. Preserve inventory and expose a configurable penalty policy.

NPCs may enter a downed state and be stabilized, rescued or removed according to faction and world rules.

### 5.4 Counterplay and clarity

Provide visual/audio indicators for wound severity, bleeding and consciousness. Include options for reduced blood effects, non-red fluid palettes, screen-shake reduction and disabling relocation. Keep gameplay state readable without requiring graphic effects.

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

## 8. Base NPC scope

### Bandit
- Human profile; ordinary injury and bleeding.
- Hostile faction; simple patrol, alert, pursuit, cover-seeking and surrender/retreat states.
- Uses only the base weapon roster and configured loadouts.

### Police
- Human profile; ordinary injury and bleeding.
- Law-enforcement faction; patrol, investigate, warn, pursue, call backup and arrest/engage states.
- Responds to witnessed aggression and faction reputation.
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

No milestone beyond M0 is started in this branch.
