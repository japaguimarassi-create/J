# Code audit — baseline after reference-mod review

Audit date: 2026-11-30  
Audited branch: `dragonblockz-ultra-remake-1.20.1`  
Audited commit: `1c45f4eea57086163c9868b4f034fb561d6a6a96`

## Scope

This is a source-level review of the current DBZUR code and datapack resources. It distinguishes implemented code from data-only definitions and from behavior that still needs client, dedicated-server or multiplayer verification. It is not a claim that every mechanic has been tested in-game.

## Current implemented foundation

- Player progression is stored in a Forge Capability with versioned NBT. Growth-capable progress values use `long`.
- Six trainable attributes feed the current Battle Power calculation.
- Training Points are charged by a progressive-cost service with saturating arithmetic.
- Race selection resolves a race definition from the datapack catalog and applies base attributes, Ki/stamina maxima and regeneration.
- Ki/stamina spending checks both balances before mutating either; regeneration is capped by the configured maximum.
- Transformation activation validates catalog membership, race family, power and global transformation mastery; active forms have upkeep.
- Technique execution is server-side and checks caster, power, nearest target, range, resources and cooldown.
- A basic actor entity loads profiles from the actor catalog. Hostile, master/mentor and ally roles have initial behavior.
- The character appearance screen can select race, era, face and hair choices and persists these through server commands.
- The Dragon Ball ledger stores seven numbered entries, dimension, block position, collection status, collector UUID and cycle in Overworld SavedData.
- The datapack catalog currently contains 911 entries in 13 categories; the visual validation task checks 289 files in five resource groups.

## Gaps found in the current code

### Priority 0 — character creation and progression correctness

1. **Class records are not connected to a selection or progression service.** The 24 class JSON definitions exist, but there is no class-selection service or class command in the current command tree. The current player class defaults to `balanced`. Class modifiers such as `stat_modifiers`, `training_discount`, `technique_affinities`, `stamina_efficiency` and `ki_control` do not currently affect the training/combat services reviewed.
2. **Race selection can be invoked repeatedly.** The public `/dbzur race <id>` command has no one-time character-creation guard or confirmation transaction. `RaceSelectionService.select` keeps the greater of the old stat and the new race's base stat rather than applying a clearly defined initial-creation policy.
3. **Race switching refills Ki and stamina.** Each successful race selection sets current Ki and stamina to their maximum. Combined with repeatable race selection, this gives a player a free refill and can create an unintended switching exploit.
4. **Character creation is not one atomic flow.** The current screen sends the race command immediately when a race card is clicked and sends appearance edits separately. It has no integrated class choice and no final confirmation step that commits a complete character profile.

**Required correction:** implement a server-authoritative character-creation transaction with validated race and class IDs, explicit confirmation, a defined one-time/reselection policy, and no free resource refill from changing identity. Preserve a migration path for existing saves.

### Priority 1 — combat behavior

1. The current technique service applies one direct hit to the nearest eligible entity. It does not yet dispatch technique-specific behavior for projectile, beam, disc, laser, explosion, barrier, charge, movement or multi-hit effects.
2. Target selection is nearest-entity based rather than a server-validated aim/ray/line-of-sight action. The current service does not implement lock-on or a user-selected target.
3. Cooldowns are held in a process-local map and cleared on logout. They are not part of the persistent player state, so relog/restart behavior is not a durable cooldown policy.
4. Technique damage uses the generic player-attack damage source. Technique kind and effect fields are not yet translated into distinct combat events and visuals.
5. Form power multipliers are currently applied in this technique damage path; a complete shared damage pipeline for melee, projectiles, beams, NPCs and forms is not yet present.

**Required correction:** introduce a common server-authoritative combat action pipeline, validated aim/targeting, typed technique effects and a deliberate cooldown persistence policy. Add boundary tests before introducing the full catalogue of attack entities.

### Priority 1 — actors, masters and NPCs

1. The 15 actor profiles feed one general-purpose actor entity type with shared dimensions and broad AI goals.
2. Hostile actors use a basic player-targeting melee path. Ally actors can follow an owner and target hostile mobs. This is not yet a faction-relation, tactical team or boss-phase system.
3. Master/mentor interaction currently displays text and offers a direct stat-training transaction. There is no lesson tree, dialogue state machine, quest offer or saga integration.
4. Profile fields such as faction, race family and visual features are catalogued, but the reviewed actor behavior does not yet implement all those fields as gameplay rules.

**Required correction:** add explicit actor behavior profiles and state machines, then connect master lessons and NPC interactions to the quest engine. Keep AI tick work bounded and server-authoritative.

### Priority 2 — Dragon Balls and world loop

1. The existing ledger is a persistent registration/collection record, not a physical Dragon Ball system.
2. Registration is currently an administrative command that records a dimension and block position. Collection is a server-validated proximity operation against that record.
3. Physical entities/items, world distribution, uniqueness across generated chunks, radar, transport, arrangement, summon sequence, dragon entities and actual wishes are not implemented in the inspected service.

**Required correction:** retain the ledger as authoritative state, then add physical entities and item lifecycle that reconcile against it on chunk load/unload. Do not let a world entity itself decide whether a collection or wish is valid.

### Priority 2 — missions, social and server features

- The 128 mission definitions and 32 event definitions are catalog records, not a running quest state machine.
- There is no native quest runtime yet for chapters, prerequisites, multiple tasks, timers, repeatability, shared progress or reward delivery.
- There is no native party/team service for invitations, roles, membership, shared rewards or friendly-fire policy.
- Territory claims and homes/warps/TPA are not part of the current DBZUR implementation.

The FTB mods are useful references for these concepts, but their presence in the uploaded reference set does not mean those systems are already integrated or should become required dependencies.

### Priority 2 — universe and exploration

- Planet records and the visual planetary-body entity exist.
- The current planetary renderer does not itself provide surface dimensions, biome generation, orbital simulation, planet-to-planet navigation, ships, landing, fuel, oxygen, gravity damage or environmental survival.
- TerraBlender can be evaluated for biome integration, but it is not a substitute for the universe registry, dimension lifecycle or spaceflight services.

## Recommended implementation sequence

1. **Character transaction:** create class selection, integrate class data, resolve the race-switch/refill issue, add confirmation and save migration tests.
2. **Progression economy:** make race and class modifiers affect the six stats, TP costs, Ki/stamina costs and training outcomes through tested formulas.
3. **Combat vertical slice:** one melee action and one Ki projectile end-to-end, including target validation, server-side effect, cooldown, sync and client visuals.
4. **Master + quest vertical slice:** one master, a lesson objective, one saga quest and a server-validated reward.
5. **Party foundation:** member/leader roles, invitations, permissions and shared quest progress.
6. **Dragon Ball loop:** physical seven-orb collection, radar, summon and one validated wish.
7. **Universe slice:** one star system, one destination planet, ship travel, landing and survival rules.

Do not scale the number of JSON definitions until their fields have operational consumers and tests.

## Verification status

The automated GitHub Actions build #121 at commit `02a6a6fb97f61af494697dcdef6c561769d13901` passed compilation and tests, validated 911 definitions and 289 visual files, and uploaded the mod JAR. This does not prove client startup, dedicated-server startup, rendering, actual gameplay or multiplayer correctness.

The audit upload-path correction is being validated separately by CI #122 at the next commit. No in-game client or dedicated-server test is claimed here.
