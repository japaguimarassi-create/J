# OriginalVerse — Combat, NPC and Enemy Runtime

## Controls
- Left mouse button: vanilla basic melee attack. Successful hits build a short combo chain.
- R: Technique I. Short-range multi-target strike; costs 16 energy; 18 ticks of cooldown.
- F: Technique II. Forward energy wave; costs 34 energy; 75 ticks of cooldown.
- C: frontal guard toggle. The guard lasts up to 120 ticks and consumes stamina while active.
- X: directional dash; costs 22 stamina; 30 ticks of cooldown.
- K/J: character screen and HUD visibility.

The HUD shows the current energy reserve, stamina, combo and clickable action tiles. All controls can be remapped.

## Resources and balance
Combat state is stored in player persistent NBT. Species potential influences the energy reserve maximum. Vitality and agility influence vanilla maximum health and movement speed. Selected class roles add modest attack or armor modifiers.

The design catalog still contains thirteen distinct energy disciplines. The current runtime uses a shared reserve meter with species-flavored particles. Separate per-discipline resource pools, conversions, overheat, and mastery remain future work.

## NPC services
20 NPC archetypes load from \`data/catalogs/npcs.json\`. Each has an ID, role, greeting and appearance variant. Right-click opens a role-gated action screen:
- mentor: talk and train
- quest: talk and start/check a hunt contract
- trader: exchange emeralds for a lineage token
- healer: restore health for emeralds
- guide: show controls
- trial: summon a Void Sentinel

The initial hunt contract completes after three OriginalVerse creature kills and grants XP and emeralds.

## Enemy framework
24 creature archetypes load from \`data/catalogs/creatures.json\`. Each has a stable ID, type, size, habitat and signature. The current shared entity class inherits Minecraft zombie melee AI; its ID changes texture, health, attack damage, movement profile, collision size and selected on-hit effects. Boss-sized entries have a telegraphed wind-up followed by a local area attack.

This is an extensible first runtime layer; the archetypes are not yet 24 unique mesh models, distinct navigation brains or biome spawn/structure systems.

## Server authority
Client combat requests carry only an enum action. The server checks profile, resources and cooldowns, selects eligible visible targets, and calculates damage and knockback. NPC requests are accepted only for a live OriginalVerse NPC in a loaded chunk within six blocks, and the requested action must be allowed for that NPC role.


## Physical structure blueprints

Four block-built structures are available by operator command:
- \`frontier_outpost\`: stone-and-spruce guard station with a Frontier Guard and Rune Scholar.
- \`mycelial_nest\`: deepslate/magma nest with three hostile creatures.
- \`void_arena\`: blackstone/obsidian boss arena with a Void Sentinel.
- \`lumen_shrine\`: quartz healing shrine with a Spirit Medic.

Use \`/originalverse structures\` to list them, then \`/originalverse structure <id>\` to build ahead of the player. The service checks world height, world border and loaded chunks before placing blocks. These are command-built beta set pieces; natural biome distribution and jigsaw/template world generation remain separate future work.


## Structure blueprints

`structures.json` defines four command-built set pieces. `/originalverse structures` lists blueprint IDs; `/originalverse structure <id>` builds one a few blocks in front of the operator and spawns its linked NPCs or enemies. The builder checks world height, world border and loaded chunks before placement. The current implementation uses explicit block layouts rather than natural jigsaw/worldgen placement.
