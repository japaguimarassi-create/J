# Arsenal Anomaly

Arsenal Anomaly is a Minecraft Java 1.20.1 Forge combat and injury mod. It is developed as an isolated project inside the `J` repository.

## Development baseline

- Minecraft: 1.20.1
- Forge: 47.4.26
- Java: 17
- Mod ID: `arsenalanomaly`

## Build

From this directory, with JDK 17 and Gradle 8.8 installed:

```bash
gradle clean test build
```

The distributable JAR is written to `build/libs/`. The repository workflow runs the same build and publishes the JAR as an Actions artifact.

## Implemented

### Weapons and ammunition

- Twelve registered firearms, from the Glock-style pistol to the AK-pattern rifle, plus revolver, machine pistols, shotguns, SMGs, modular/battle rifles, sniper rifle and light machine gun.
- Four ammunition classes with dedicated items and crafting recipes.
- Server-side hitscan, block obstruction, weapon-specific damage/range/cooldown and magazine state.
- Weapon tooltips show current rounds, magazine capacity, damage, range, ammunition class and per-weapon spread.
- Every firearm has a distinct spread value; the bolt-action sniper is the most accurate, while shotguns and automatic weapons have wider dispersion. Spread is sampled inside a circular cone.
- Glock, revolver, shotguns and battle/sniper rifles are semi-automatic/manual; the machine pistol, both SMGs, AK-pattern rifle, modular rifle and LMG support hold-to-fire full-auto.
- Pump shotgun fires eight pellets per shell; double-barrel fires ten. Damage is distributed across the pellet rays.
- Player accuracy responds to arm/hand trauma, movement, sprinting, airborne state and accumulating recoil. Recoil decays while the weapon is carried.
- Firing produces muzzle smoke/flame and impact particles; firing mode, recoil and shotgun pellet count are shown in the tooltip.
- Reload consumes one ammunition item per round, supports partial magazines and reads compatible stacks across the inventory.
- Sneak-use reloads; ordinary use fires semi-automatic weapons once or keeps automatic weapons firing while held.

### Injuries and recovery

- Persistent injury state on living entities with blood reserve, bleeding rate, shock and consciousness.
- Separate persistent trauma scores for supported body regions, including left/right arms, hands, thighs, legs and feet.
- Region-aware wound severity for supported humanoids, including left/right limb mapping from impact position, with conservative generic handling when anatomy is unknown.
- Severe leg trauma applies movement penalties; arm/hand trauma increases the user's firearm spread until treated.
- Incapacitation restricts movement and blocks attacks and normal item use; bandages and first-aid kits remain usable for self-treatment.
- Configurable blood-loss thresholds, shock threshold, critical wound bleed-out window, global bleeding multiplier and fatal exsanguination.
- Bandages reduce bleeding, repair some regional trauma and slightly reduce shock; first-aid kits stop bleeding, repair more trauma and restore blood/shock.
- Medical supplies can treat the user or another supported living entity and restore a small amount of Minecraft health.
- An optional action-bar injury indicator shows blood, bleeding, shock, total regional trauma and consciousness while the player is injured.
- Bed interaction can recover an incapacitated player when enabled in server config.
- After a configurable 90-second default incapacitation delay, safe extraction searches the saved respawn point and then world spawn. It checks loaded chunks only, solid dry ground, collision, world border and nearby monsters; if none is safe, it retries later without forcing a teleport.
- Police NPCs search for nearby incapacitated players and perform emergency stabilization.

### Human NPCs

- Exactly two initial human faction entities: Bandit and Police.
- Faction-aware targeting, retaliation, wandering, spawn eggs and separate original pixel-art skins.
- Police carry a modular rifle and iron armor; bandits carry an AK-pattern rifle and leather armor. Both use ranged hitscan AI with faction-specific magazine/reload timing, muzzle effects and impact feedback.
- Equipped firearms and armor have dedicated humanoid render layers.
- Bandits can target non-creative/non-spectator players; police target hostile opposing-faction NPCs and can aid downed players.

### Vengeance consequence framework

- Datapack-defined final-death mappings can replace a configured living entity with another registered living entity.
- The replacement is spawned only in already-loaded nearby chunks and only at a collision-free position; the source entity's custom name is preserved.
- Generated replacements are tagged to prevent recursive transformation chains. A server config toggle can disable the feature.
- No default JJK mappings are bundled. A maintained JJK adapter/datapack must declare verified source and replacement entity IDs; cursed-energy eligibility and canon-specific Naoya rules are not guessed.

### Compatibility foundation

- Entity profile registry with provider support and datapack JSON reload.
- Conservative unknown-entity fallback: anatomy, blood and species are not guessed.
- Optional DragonMineZ bridge using reflection, so DragonMineZ is not a required dependency.
- Optional Jujutsu Craft profile provider for known entity identifiers.
- The adapters are profile bridges, not full gameplay integrations: DragonMineZ's Ki/stamina/form snapshot is read, but Ki-based mitigation, stamina costs and transformation rules are not yet applied. The Jujutsu Craft provider does not yet read cursed energy, techniques or eligibility data for canonical vengeful curses.
- Dragon Ball characters are never reclassified as cursed spirits.

## Controls

- Hold a firearm and use it to fire; keep holding automatic weapons for continuous fire.
- Sneak and use a firearm to reload. Compatible ammunition is consumed per bullet; partial loads are supported.
- Use a bandage or first-aid kit to treat yourself.
- Use a medical supply while targeting another supported living entity to treat them.
- Police NPCs can independently stabilize incapacitated nearby players. At range, they engage hostile targets with their equipped rifles.
- Interact with a bed while incapacitated for configured recovery.

## Datapack vengeance mapping

Add a JSON file at `data/<your_namespace>/vengeance_profiles/<name>.json`:

```json
{
  "source": "your_jjk_addon:eligible_sorcerer",
  "replacement": "your_jjk_addon:vengeful_spirit"
}
```

The IDs must be exact registered entity IDs. Mappings are applied after a living entity's death, and the replacement must be a living entity. The engine checks loaded chunks and collision-free nearby positions; it never forces chunk loading. No mapping is enabled by default.

## Server configuration

The server config is created under `config/arsenalanomaly-server.toml`. The injury section controls bleeding intensity, critical bleed-out time, incapacitation thresholds, bed recovery, safe-extraction delay/recovery, action-bar feedback and whether complete blood loss is fatal. The vengeance section can disable datapack-defined death consequences.

## Still in development

- Dedicated 3D weapon meshes, custom first-person/third-person poses, reload/fire animations and original soundscape.
- Physical projectile simulation, penetration, bullet drop, armor penetration/mitigation and advanced ballistics. Current fire uses server-side hitscan with spread, recoil and shotgun pellet rays.
- Model-bone anatomical hit volumes and dedicated first/third-person weapon animations; current persistent regional trauma uses height/lateral hit mapping as an approximation.
- Full graphical medical HUD, custom injury audio, ragdoll/downed animations and NPC casualty transport. Player safe extraction is implemented as a configurable server-side recovery action.
- Arrest/interrogation, backup dispatch and NPC transport of casualties.
- Deep native DragonMineZ integration for Ki shielding, stamina, transformations and race-specific damage rules.
- Deep Jujutsu Craft integration for cursed-energy mechanics and verified death/vengeful-curse eligibility.
- In-game multiplayer/runtime validation across modpacks. CI compilation and core logic assertions do not replace in-game testing.

The core systems are intentionally modular: datapack entity profiles and optional adapter providers can extend compatibility without making other mods mandatory.
