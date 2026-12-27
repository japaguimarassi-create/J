# Alpha status

## Version 0.4.0-alpha — source implementation

- Rojo project manifest and pinned Rojo toolchain.
- Enclosed arena with cover, pillars, spawn and destructible physics crates.
- Eight grey R15 NPCs with ragdoll prompts and timed respawn.
- R15 ragdoll preparation/recovery for NPCs and player characters, including death ragdolls.
- Basic NPC awareness and follow behavior.
- Server-authoritative camera-aimed weapons with cooldowns, equipped-tool checks, raycast range and damage attribution.
- Pulse Blaster starter weapon and three special weapons unlocked at 45 NPC eliminations.
- Purple hit and non-graphic splatter effects, area damage, and destructible crate durability.
- Server-side elimination leaderboard and DataStore-backed kill persistence.
- Server-created drag prompts and physics constraints for ragdolled NPCs.
- Mobile ragdoll control, keyboard/gamepad shortcuts, aim reticle, and QA report HUD.
- QA agent with report persistence in ServerStorage and DataStore.

## Validation boundary

Source is checked through GitHub. GitHub Actions compiles Luau source with the official Luau compiler and packages the place with Rojo. No Roblox Studio runtime session has yet been executed. R15 constraint stability, camera aim/hit registration, drag forces, mobile UI, NPC respawn, persistence permissions, multiplayer replication, and performance still require actual Roblox runtime validation. Automated checks distinguish source wiring from runtime-only checks.

## Release boundary

This branch is a QA/development build and intentionally retains the test agent. A separate release candidate must be created after reviewing the live test report. No Universe ID, Place ID, or publishing credential is configured. Publish only to a newly created Ragdoll Universe experience. Do not reuse identifiers from Eclipse Slayer, Collision Battlestar, or other experiences.
