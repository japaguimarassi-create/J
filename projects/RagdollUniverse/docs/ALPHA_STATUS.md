# Alpha status

## Version 0.3.0-alpha — source implementation

- Rojo project manifest and pinned Rojo toolchain.
- Enclosed arena with cover, pillars, spawn and destructible physics crates.
- Eight grey R15 NPCs with ragdoll prompts and timed respawn.
- R15 ragdoll preparation/recovery for NPCs and player characters.
- Basic NPC awareness and follow behavior.
- Server-authoritative hitscan weapon tools, cooldowns, range checks and damage attribution.
- Pulse Blaster starter weapon and three special weapons unlocked at 45 NPC eliminations.
- Purple hit and non-graphic splatter effects, area damage, and destructible crate durability.
- Server-side elimination leaderboard and DataStore-backed kill persistence.
- Mobile ragdoll control, keyboard shortcut, and QA report HUD.
- QA agent with report persistence in ServerStorage and DataStore.

## Validation boundary

Source is checked through GitHub and Rojo packaging. No Roblox Studio runtime session has yet been executed. R15 constraint stability, tool activation and hit registration, mobile UI, NPC respawn, persistence permissions, multiplayer replication, and performance still require actual Roblox runtime validation. Automated checks cover only the systems they can inspect without simulating multiple clients.

## Release boundary

This branch is a QA/development build and intentionally retains the test agent. A separate release candidate must be created after reviewing the live test report. No Universe ID, Place ID, or publishing credential is configured. Publish only to a newly created Ragdoll Universe experience. Do not reuse identifiers from Eclipse Slayer, Collision Battlestar, or other experiences.
