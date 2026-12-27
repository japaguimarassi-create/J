# Eclipse: Blood & Breath — Integrated combat hardening

This package patches the original Rojo source after the original alpha archive is extracted. It does not install a second combat controller or duplicate the existing client HUD.

## Applied to the original source

- Server cooldowns are committed only after character, profile, combat-lock and energy checks pass.
- Combat requests are restricted to the six supported actions and rate-limited to 18 requests per second per player. Block release is always accepted so a dropped input cannot leave a player stuck blocking.
- Player attack hitboxes and faction skills respect walls through server-side raycasts.
- NPC melee and boss attacks respect obstruction, dodge remains invulnerable for its configured duration, and missing character roots are handled safely.
- Existing faction rules, enemy-only targeting, energy economy, combat feedback, wind-ups, recovery, HUD and mobile buttons remain the source of truth.

## Integration

`integrate.py` receives the extracted project directory and applies exact, one-time source transformations to:

- `src/server/Services/CombatService.lua`
- `src/server/Services/NPCService.lua`

It fails closed if the expected original source does not match exactly. The validation workflow builds both an untouched baseline and an upgraded candidate. The publishing workflow applies the same integration before building and publishing.

## Validation limits

Rojo build success confirms project structure and serialization, not Roblox runtime behavior. Still required in Roblox Studio: two-client combat, mobile touch, gamepad, NPC wall obstruction, boss area attack, death/respawn during wind-up, energy regeneration, DataStore round-trip and live server observation. The package does not claim those tests have passed.
