# Eclipse: Blood & Breath — Upgrade Pack

This additive package is isolated from the original alpha archive and does not replace the original branch.

## Included
- Server-owned combat decisions and damage.
- Light, heavy and skill attacks with independent cooldowns and stamina costs.
- Server-side spatial hit detection.
- Blocking with damage reduction and stamina upkeep; guard breaks at zero stamina.
- Player-versus-player damage disabled by default; same-faction damage is also denied when faction attributes are present.
- Directional dodge and stamina regeneration.
- Keyboard, gamepad and ContextActionService touch-button input.

## Installation
Copy the package files into the matching services in the existing Rojo source tree:
- ServerScriptService/EclipseUpgrade/CombatConfig.lua as a ModuleScript.
- ServerScriptService/EclipseUpgrade/CombatService.server.lua as a Script.
- StarterPlayer/StarterPlayerScripts/EclipseCombatInput.client.lua as a LocalScript.

Do not install this alongside the existing combat controller until its attack, block, dodge, stamina and skill handlers have been reconciled. The original alpha already has a combat system; running two controllers simultaneously would duplicate input and damage. Treat this package as a candidate replacement for those handlers, not as a second combat system.

## Integration contract
The server creates ReplicatedStorage.EclipseUpgradeRemotes.CombatRequest. Clients may request only Light, Heavy, Skill, Dodge, BlockStart and BlockEnd. Damage, stamina, cooldowns and hit detection are calculated by the server. Client-supplied damage, targets, positions and cooldown values are never accepted.

Player attributes exposed for HUD integration:
- EclipseStamina: current stamina, 0–100.
- EclipseBlocking: whether the server considers the player to be blocking.

## Release validation
This source package has not yet been executed in Roblox Studio. Before release, test with two clients: NPC damage, PvP policy, faction restrictions, attack reach, wall obstruction, respawn reset, stamina regeneration, mobile touch controls, gamepad controls and DataStore behavior.

## Tuning
Edit CombatConfig.lua to adjust costs, damage, cooldowns, ranges and hitbox dimensions. Keep balance-critical values server-side.
