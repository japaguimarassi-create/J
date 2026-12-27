# Ragdoll Universe

Independent Roblox ragdoll sandbox. This repository branch is a private QA/development build, not a published experience.

## Current build — 0.4.0-alpha

Implemented in source:
- Enclosed physics arena with spawn, cover, pillars and movable physics crates.
- Eight grey R15 NPC dummies with touch/gamepad/keyboard ragdoll interaction and automatic respawn.
- Server-prepared R15 ragdoll/recovery for NPCs and player characters, including automatic ragdoll on death.
- Basic NPC awareness and player-follow behavior.
- Server-authoritative camera-aimed Pulse Blaster and three special weapons.
- Three special weapons unlock together at 45 credited NPC eliminations.
- Server cooldown, equipped-tool validation, bounded raycasts, damage attribution and kill credit.
- Purple stylized impact and splatter effects, area damage, knockdown response and destructible crate durability.
- Server-side kill leaderboard and DataStore load/save with retry and autosave.
- Mobile ragdoll button, keyboard R/gamepad Y shortcut, camera reticle and Roblox Tool hotbar support.
- NPC drag prompts using server-created AlignPosition/AlignOrientation constraints; dead ragdoll bodies can be dragged until despawn.
- QA agent with structured server report storage under ServerStorage/RagdollUniverse/Reports.

## Test report storage

- `ServerStorage/RagdollUniverse/Reports/latest.json`: complete JSON report.
- `ServerStorage/RagdollUniverse/Reports/Summary`: readable summary.
- `ServerStorage/RagdollUniverse/Reports/Results`: one JSON StringValue per test.
- `ServerStorage/RagdollUniverseTestReport`: compatibility copy.
- DataStore `RagdollUniverse_TestReports_v1`, key `latest`: persistent QA report when API access is enabled.

The folder is server-private. Inspect it in Roblox Studio Explorer under ServerStorage. The HUD and report RemoteFunction are player-facing alternatives. The report distinguishes local server-folder persistence from DataStore persistence. Enable **Game Settings → Security → Enable Studio Access to API Services** in a published private test experience to validate DataStore access.

## Known remaining work

- End-to-end runtime validation of weapon aim/hit registration, drag physics, death ragdoll, mobile UI, and recovery behavior.
- Automated multi-client load testing.
- Advanced NPC decision-making, expressive facial animation, vehicles, and broad environment destruction.
- Performance tuning across real mobile, PC and gamepad clients.

The test agent marks missing or runtime-only checks as `NOT_IMPLEMENTED`; source-level wiring checks do not claim that real-client physics passed.

## Build

Requires Rokit and Rojo.

```sh
rokit install
rojo build default.project.json --output build/RagdollUniverse.rbxlx
```

GitHub Actions validates project JSON, compiles every Luau source file with the official Luau compiler, builds the Rojo place artifact and uploads it. A successful CI build verifies syntax and packaging, not Roblox runtime behavior.

## Release gate

This branch intentionally retains the QA NPC. Do not treat it as the public release build. After the QA report is reviewed and runtime defects are fixed, create a separate release candidate without the test agent and QA-only UI. Before public launch, test R15 physics, all controls, combat, drag/recovery, respawn, kill credit, unlocks, DataStore persistence, multiplayer replication, performance, and moderation.

No Universe ID, Place ID, or Roblox publishing credential is configured here. Create a separate new Ragdoll Universe experience and verify its own IDs. Never reuse identifiers or API keys from Eclipse Slayer, Collision Battlestar, or any other game. Never commit secrets to source.
