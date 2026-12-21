# Cursed Legacy — Calamity-inspired Jujutsu RPG

Minecraft Forge 1.20.1 · Java 17 · Forge 47.4.32

A native Minecraft RPG adaptation inspired by the systems and progression of **Calamity (Roblox)**. This is not the Terraria mod. No Roblox assets, proprietary game code, or external Roblox services are bundled.

## Current alpha foundation

- Per-entity persistent profile storage through Minecraft persistent NBT.
- Yen economy with selector-aware administrator commands.
- Cursed Energy, maximum CE, output, curse level, and vow-link administration.
- Technique, clan, and path identity assignment.
- A Binding Vow option catalog with sacrifices, rewards, activation modes, durations, and target scopes.
- Administrator commands to grant, remove, and clear vow options.
- GitHub Actions build workflow and initial unit tests.

## Administrator commands

All administrative commands require permission level 2 (operator).

### Yen

```text
/yen set <targets> <amount>
/yen add <targets> <amount>
/yen take <targets> <amount>
/yen get <targets>
```

Examples:

```text
/yen set @s 25000
/yen add @a 500
/yen set @e[type=minecraft:zombie] 0
/yen get @p
```

Entity selectors are accepted. Yen is stored on each selected entity, so `@e` is supported; for a normal economy, use players or a filtered selector.

### Character stats

```text
/calamity admin stats set <ce|maxce|output|curselevel|links> <targets> <value>
/calamity admin stats add <ce|maxce|output|curselevel|links> <targets> <value>
/calamity admin stats take <ce|maxce|output|curselevel|links> <targets> <value>
```

Examples:

```text
/calamity admin stats set maxce @s 1200
/calamity admin stats set ce @s 1200
/calamity admin stats set maxce @a 2000
/calamity admin stats set output @p 150
/calamity admin stats set curselevel @s 10
/calamity admin stats set links @s 12
```

Direct operator aliases are also available: `/ce set|add|take`, `/maxce set|add|take`, `/output set|add|take`, `/curselevel set|add|take`, and `/vowlinks set|add|take`, each followed by `<targets> <value>`. Bounds: maximum CE 1,000,000,000; output 0-200%; curse level 0-10; links 0-12. Current CE is clamped to maximum CE.

### Technique, clan, and path

```text
/calamity admin identity technique set <targets> <id>
/calamity admin identity clan set <targets> <id>
/calamity admin identity path set <targets> <id>
```

### Vow options and custom vow forging

```text
/calamity vows
/calamity admin vow grant <targets> <option_id>
/calamity admin vow remove <targets> <option_id>
/calamity admin vow clear <targets>
/calamity admin vow forge <targets> <name> <sacrifice> <reward> <activation> <duration> <scope> <condition> <move>
```

Example — forge a body vow that trades a left-arm restriction for technique damage:

```text
/calamity admin vow forge @s "Focused Output" left_arm technique_damage_25 always permanent body none none
```

Example — forge a conditional move vow:

```text
/calamity admin vow forge @p "Last Stand" health_tenth guard_break conditional ten_seconds move health_below_50 black_flash
```

For body vows, use `body none none`. For move vows, give the bound move ID. For non-conditional activations, the condition must be `none`. A conditional vow must use one of the listed conditions. The command validates Link balance and stores the custom vow in the entity's persistent profile.

The catalog defines the sacrifice/reward economy and the custom vow metadata. Actual live gameplay effects, the player-facing Shrine builder, pact flow, and Vow Breaker enforcement are still planned systems; storing a vow does not yet apply its buff or penalty.

### Profile and reset

```text
/calamity profile
/calamity admin reset <targets>
```

Reset removes only this mod's profile compound from the selected entities.

## Binding Vow design

The Calamity reference model is preserved:

- Sacrifice something to earn Links.
- Spend Links on an effect.
- Bind the vow to the body or one move.
- Choose an activation: always, in-fight toggle, hold, or conditional.
- Choose duration: ten seconds, until death/logout, or permanent.
- Conditional triggers include low health, knockdown, grab, and guard break.

The catalog includes sacrifices (arms, legs, life, chant, health, cursed energy, reversal resource, moves, behavioral oaths) and rewards (damage, reduction, CE capacity/regeneration, RCT speed, Black Flash rate, one-time effects, and move modifiers). Poison and lifesteal are marked as original Cursed Legacy additions.

Community-observed values are represented explicitly: arms 12 Links, legs 10, one life 12, and chants 2-6 (default 4). Other costs are balancing defaults created for this mod because a reliable public cost table was not available. The reported 12-Link ceiling and damage caps are configurable design defaults, not official constants.

## Central Binding Vow HUD

Press **V** to open or close the central Binding Vow interface (configurable in Controls).
The panel is client-side, non-pausing, and requests the player's authoritative profile from the server when opened.

The alpha HUD includes:
- Editable vow name and bound move ID.
- Cycle controls for sacrifice, reward, activation, duration, target, and conditional trigger.
- A live Link balance preview and the current stored-vow count.
- A recent-vows display and a profile refresh action.
- Server-side validation and persistence through the existing VowNetwork channel.
- Portuguese (Brazil) and English key labels.

The HUD currently creates one sacrifice/reward pair per vow. Multiple sacrifices/rewards, editing/deleting existing vows, live effect application, and Vow Breaker enforcement remain planned work. The HUD does not claim a vow is active merely because it has been saved.

## Build

Requires JDK 17. GitHub Actions uses Gradle 8.8 and builds against Forge 1.20.1-47.4.32.

```bash
gradle --no-daemon clean build
```

Output: `build/libs/calamity-0.1.0-alpha.jar`

## Planned systems

1. Shrine menu and interactive vow creator with validation, preview, and save.
2. Real sacrifice application, oath tracking, conditional triggers, and Vow Breaker penalties.
3. Combat state, stamina, dodge, perfect dodge, parry, clash, aerial strings, and weapon movesets.
4. CE output controls, techniques, mastery, skill trees, paths, and clan passives.
5. Domains, RCT, Black Flash, summons, bosses, quests, crafting, shops, and trading.
6. Client HUD, keybinds, server-authoritative packets, animations, and effects.
7. Data-driven configs/datapacks and dedicated-server integration tests.


## Visual reconstruction assets

The reviewed visual resource pass includes sixteen weapon/tool inventory textures and models, twelve technique sigils, eleven status icons, seven effect sprites, a 59-glyph icon atlas, a twelve-portrait boss atlas and twenty-one panel textures. The build reads the 256x256 symbol atlas under visual-source/atlases/. GitHub Actions also runs tools/generate_visual_assets.py to create transparent weapon and boss atlases; Gradle validates and packs those when present, with offline fallbacks. Twenty-one screen panels are generated by panel-specific Gradle drawing routines.

Press **G** to open the Central HUD, then choose **Boss Roster** to view the twelve portrait cards. The **Binding Vows** button remains on the same panel. The Boss Roster is a visual catalog only; boss spawning, AI and combat behaviors are separate systems.

See [VISUAL_RECONSTRUCTION.md](VISUAL_RECONSTRUCTION.md) for implementation boundaries and [VISUAL_SOURCE_CATALOG.md](VISUAL_SOURCE_CATALOG.md) for the public reference inventory. Weapon/tool items still need their complete movesets and combat behavior.
