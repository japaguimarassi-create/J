# Calamity parity and implementation specification

This is the implementation reference for recreating the gameplay loop of **Calamity (Roblox)** as a native Minecraft Forge RPG. It is intentionally distinct from Terraria's Calamity mod.

## Fidelity rules

- Recreate the systems and player-facing behavior, not Roblox code, proprietary assets, or network services.
- Keep the game's known structures recognizable: character-point creation, clan/path/technique synergy, life modes, sorcerer/curse-user routes, shrine skill trees, CE/output management, weapons, combat defense, Yen economy, and Custom Binding Vows.
- Where public community guides disagree or omit exact numbers, expose a balance setting and document the chosen default.
- Keep original extensions clearly labelled so they are not mistaken for mechanics already present in the Roblox game.

## Character creation and build budget

Target model:
- Eight stages: appearance, clan, path, cursed technique, perks, flaws, life mode, confirmation.
- 20 base Character Points; flaws can add up to 10 extra points.
- Clans modify stats and may reduce the cost of matching techniques or paths.
- Paths include standard Sorcerer and Heavenly Restriction variants (Barely Any Cursed Energy, Overwhelming Cursed Energy, and No Cursed Energy).
- Technique choice is optional; a no-technique build can put more points into physical systems and passives.
- Innate traits and mutually exclusive perks/flaws are separate from the clan selection.

The current alpha stores technique, clan, and path IDs. It does not yet implement the creator UI or the 20-point validator.

## Life mode, sides, and progression

- Life mode is selected per character slot: Permadeath or Infinite Lives.
- Permadeath uses a limited-life loop; Infinite Lives is the safer respawn loop.
- Sorcerer and Curse User are separate progression sides. Side changes are possible, but the mission and rank-up routes differ.
- Progression should cover Curse Level, Grade, Reputation, assessments, missions, Cursed Grounds, Veils, bosses, dungeons, and raids.
- Permadeath and Infinite Lives should be configurable world/server rules, not mixed character flags in multiplayer.

The exact numerical experience multipliers and rank thresholds should be settings-backed and tested during balancing.

## Shrine and skill tree

Shrines are the central progression station. The target menu has:
1. Skill Tree
2. Statistics
3. Binding Vows
4. Travel

The skill tree uses three main trunks:
- Cursed Technique / Heavenly Restriction
- Strength and Martial Arts
- Defense and Guard Styles

Individual moves may have mini-trees. Later milestones unlock high-impact keystones, including a Curse Level 30 tier. A respec-all action should refund invested points without deleting unlocked content.

## Combat model

The combat target includes:
- Light attack strings with aerial follow-ups.
- Charged attacks and heavy guard-break attacks.
- Directional dash and double-jump mobility.
- Perfect Dodge timing.
- Block, parry, and clash/QTE resolution.
- Stamina and Cursed Energy as separate combat resources.
- CE Output control as a percentage of available output.
- Black Flash chance and a ZONE meter.
- RCT recovery tied to combat state and its own resource.
- A 12-slot move arrangement over switchable hotbars.
- Technique and weapon movesets, not just passive stat modifiers.
- Shikigami/summon control for techniques that use them.

Server authority must decide damage, cooldowns, parries, vow activation, and resource changes. Client packets only request an action; they must not directly decide a hit.

## Weapons, economy, and world loop

- Weapons change the combat move set and are not only cosmetic items.
- Yen is earned from missions, enemies, and drops, then spent at vendors for weapons, ammunition, gear, and crafting supplies.
- Inventory includes equipment slots, storage, and special technique-specific storage.
- The progression loop should feature Cursed Objects, Cursed Grounds, Veils, missions, bosses, dungeons, and raids.
- Trading and Black Market access unlock through progression, with the target Curse Level 10 gate configurable.

## Binding Vow parity

Every custom vow is assembled from:
- One or more sacrifices that generate Links.
- One or more rewards that consume Links.
- A trigger: Always, In Fight toggle, Hold, or Conditional.
- A duration: short timed, until death/logout, or permanent.
- A target: the character's body or a chosen move.
- Optional condition/behavior restrictions and a named vow.

Sacrifice categories include body restrictions, health/CE/reversal sacrifices, moves the player promises not to use, behavioral oaths, chant wind-up, and situational conditions. Reward categories include technique/physical damage, damage reduction, maximum CE, regeneration, RCT speed, Black Flash frequency, one-time recovery/cooldown effects, and move properties such as bleed, guard break, unblockable or unparryable.

A vow violation must be checked server-side and apply a clear Vow Breaker penalty. Conditional vows that simply deactivate outside their health/trigger range must not be treated as broken.

Pacts between players should require both parties to accept, save both sides of the agreement, and define what happens if one party disconnects or dies.

## Administrator command surface

All admin commands require operator permission (level 2). Selectors should be supported anywhere entity targets are accepted, including `@s`, `@p`, `@a`, and filtered `@e`.

Initial commands:
- `/yen set|add|take|get <targets> [amount]`
- `/ce set|add|take <targets> <value>`
- `/maxce set|add|take <targets> <value>`
- `/output set|add|take <targets> <value>`
- `/curselevel set|add|take <targets> <value>`
- `/vowlinks set|add|take <targets> <value>`
- `/calamity admin stats ...` equivalent grouped command.
- `/calamity admin identity technique|clan|path set <targets> <id>`
- `/calamity admin vow grant|remove|clear|forge ...`
- `/calamity profile` and `/calamity admin reset <targets>`

Selectors target entities rather than only players because the command API supports @e. Character systems should still normally be assigned to player entities; mob-targeting is useful for testing and admin debugging.

## Current alpha vs. later work

Implemented in source:
- Forge 1.20.1 / Java 17 project scaffold.
- Per-entity persistent profile values for Yen, CE, output, Curse Level, Links, technique, clan, path, and stored vow IDs.
- Selector-based operator commands.
- A Binding Vow option catalog and Link accounting.
- Custom vow storage with validation for activation, duration, target, and conditional trigger.
- Automated Gradle build and unit-test workflow.

Not yet implemented:
- Character creator, point spending, actual clan/technique stat trees, life modes, Grade/mission logic.
- Shrine screens, player-side vow builder, applying/removing live vow buffs and sacrifices.
- Vow Breaker detection, pact consent, and death/logout duration processing.
- Combat moves, hitboxes, parry windows, Perfect Dodge, clashes, Black Flash, RCT, domains, summons, bosses, and weapon move sets.
- HUD, client keybinds, animations, multiplayer UI, and datapack-driven content.

This status is intentional: a stored profile or vow record is not represented as a completed in-world mechanic until the server-side effect and tests exist.
