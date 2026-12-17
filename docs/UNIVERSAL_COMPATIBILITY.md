# Universal Mod Compatibility — Adapter Authoring Guide

## Purpose

Arsenal Anomaly is designed to coexist with any Minecraft mod focused on combat, action, characters, creatures, transformations or supernatural abilities. This document defines how to add compatibility without making the core depend on a particular franchise.

## Current implementation status

The runtime has a neutral entity-profile record, ordered provider hooks, explicit built-in profiles, datapack JSON overrides, a reload listener and a safe unknown-entity fallback. The current profile schema covers humanoid anatomy, bleeding support and bleeding resistance. Two guarded profile bridges are now present: a reflection-based DragonMineZ provider and a registry-pattern-based Jujutsu Craft provider. They do not yet implement external energy/damage rules, transformation logic or vengeance outcomes. The injury engine now also includes bandage/first-aid treatment, fatal blood loss and a police-NPC stabilization action; these are base-mod behaviors rather than compatibility guarantees.

## Verified first-party integration targets

The active Forge 1.20.1 baseline has two concrete integration targets:

- **Jujutsu Craft (Sorcery Fight)** — Forge 1.20.1; latest verified release in this research is v51 (CurseForge file 9146690). The mod namespace is `jujutsucraft`; its public source is not available, so the adapter must stay registry/event based and must not depend on private fields or guessed internal capability names. The mod's add-ons, including Jujutsu Kaisen Ultimate (Reworked), are separate optional integrations. Jujutsu Craft's license is All Rights Reserved; no Jujutsu Craft assets or code may be bundled without permission.
- **DragonMine Z** — Forge 1.20.1, Java 17, mod ID `dragonminez`. Its source is public and documents the optional add-on surface: `DMZEvent` Forge events, `StatsCapability`, `StatsData`, character race/form data and Ki/stamina resources. The current Arsenal adapter uses reflection so DragonMine Z remains optional and no DMZ classes are linked into the base mod. It reads the player race, active form and Ki/stamina snapshot when available; the profile provider currently maps known races to anatomy/bleeding profiles. It does not yet change DMZ damage mitigation, Ki consumption or transformation logic.
- **Jujutsu Craft runtime profile adapter:** when `jujutsucraft` is loaded, it maps player characters to human users and known cursed-spirit registry-name patterns to bloodless spirit profiles. Unknown entities fall back safely. This adapter does not yet read cursed-energy reserves, technique states or domain/barrier defenses; those require a verified public API or a version-specific compatibility contract.

Cursed Awakening is not the JJK target for this branch's current baseline: its recent build is Fabric 1.21.1, while Arsenal Anomaly is Forge 1.20.1. Keep it as a separate future loader/version adapter rather than mixing it into the 1.20.1 Forge integration.

## Compatibility promise

The framework has three tiers:

1. **Generic detection:** living entities and standard Minecraft damage behavior work without a special integration.
2. **Data profile:** a JSON/datapack profile teaches the mod about an entity's species, hit regions, regeneration and resistances.
3. **Native adapter:** a small optional integration module uses the other mod's supported API for custom energy, forms, barriers, resurrection, damage rules and special deaths.

A truly universal framework cannot safely guess undocumented behavior inside every mod. Unknown targets receive safe generic behavior; complete franchise fidelity requires a supported API or a maintained adapter.

## Adapter responsibilities

An adapter must:
- identify its target mod using stable mod IDs and supported version ranges;
- load only when that mod is present;
- avoid direct references to absent classes;
- register profiles, damage channels and optional event listeners through the provider hook;
- delegate custom defense and damage resolution to the target mod's public API;
- read or spend energy only through authorized API methods;
- distinguish regeneration, healing, immortality, resurrection and transformation;
- identify final death before allowing a post-death consequence;
- expose limitations and compatibility status;
- fail closed without disabling the base mod.

## Profile resolution

Priority order:
1. Native adapter profile.
2. Server-approved datapack override.
3. Bundled generic profile.
4. Safe unknown-entity profile.

A profile may describe biological/supernatural/constructed taxonomy, body plan, model-region mapping, conventional damage response, armor, regeneration, fluid, damage channels, external resource requirements, death policy and optional vengeance outcome.

Unknown or unverified anatomy uses one generic hit region. It must not receive guessed head, neck or heart critical zones.

## Damage and energy

Core damage channels are labels, not universal powers. Physical, projectile, impact, fire, cold, electric, magic, spiritual, Ki, chakra, mana and cursed energy are distinct channels. The core never creates duplicate external energy bars and never converts an unsupported channel into a bypass.

## Consequence and vengeance

Vengeance is opt-in per setting. Each adapter explicitly declares eligible categories, exclusions, canonical templates, generated archetypes and whether the source death is final. A Saiyan, superhero, demon, robot or cartoon character is never automatically converted into a JJK curse.

## Datapack-defined vengeance consequences

The base mod now includes a server-side final-death consequence registry. A datapack may map one exact source entity registry ID to one exact replacement entity registry ID. Add a JSON file at `data/<namespace>/vengeance_profiles/<profile>.json`:

```json
{
  "source": "myjjkaddon:eligible_sorcerer",
  "replacement": "myjjkaddon:vengeful_spirit"
}
```

The replacement must be a registered living entity. The server checks nearby already-loaded chunks and collision-free positions before spawning it; it never loads chunks to place a consequence. The replacement inherits the source entity's custom name, and a persistent marker prevents recursive transformation chains. The server config key `vengeanceEnabled` can disable all configured consequences. There are no bundled mappings by default.

This mechanism is an explicit mapping engine, not automatic canon recognition. The current Jujutsu Craft profile provider does not yet verify cursed-energy, technique, sorcerer/cursed-user status or final-death eligibility. A JJK-specific datapack should only be authored after exact source and replacement entity IDs and the mod's lore eligibility rules are verified. No default Naoya or other character mapping is guessed.

## Datapack profile format

Place JSON files in `data/<namespace>/entity_profiles/<file>.json`. Each file declares one entity type:

```json
{
  "entity": "minecraft:zombie",
  "profile": "example:undead_humanoid",
  "humanoidAnatomy": true,
  "supportsBleeding": false,
  "bleedingResistance": 1.0
}
```

Datapack profiles override bundled profiles. Native provider hooks take precedence over datapack profiles. Invalid files are logged and skipped rather than disabling the mod.

## Suggested adapter package layout

- `integration-<modid>/manifest.json` — target IDs, versions, API strategy and status.
- `profiles/` — entity profiles and mappings.
- `damage/` — channel translation and damage delegation.
- `energy/` — resource queries and authorized costs.
- `forms/` — transformations and form-specific profiles.
- `death/` — final-death detection and consequence rules.
- `tests/` — integration tests and supported-version fixtures.
- `README.md` — setup, limitations, attribution and troubleshooting.

## Required test cases

- Target mod absent.
- Target mod installed at each supported version.
- Unsupported target version.
- Unknown entity from target mod.
- Standard damage, armor and immunity.
- Custom energy present, depleted and unavailable.
- Regeneration during active bleeding.
- Transformation during combat.
- Resurrection after a death event.
- Final death and duplicate event delivery.
- Multiplayer server/client synchronization.
- Two adapters claiming the same entity.
- Datapack override disabled by server policy.

## Initial integration sequence

1. JJK: cursed spirits, sorcerers, cursed users, cursed energy, reversed energy and canonical vengeance mapping.
2. Dragon Ball: species, Ki, transformations, durability and regeneration.
3. Generic fantasy/magic adapter test.
4. Superhero/sci-fi adapter test.
5. Community-authored profiles and adapters.

The order is a development sequence, not a restriction on which mods may eventually be supported.
