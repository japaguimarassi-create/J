# Ragdoll Universe

Independent Roblox ragdoll sandbox. This repository branch is a private QA/development build, not a published experience.

## Current build — 0.3.0-alpha

Implemented in source:
- Enclosed physics arena with spawn, cover, pillars and movable crates.
- Eight grey R15 NPC dummies with touch/gamepad/keyboard interaction and automatic respawn.
- Server-prepared R15 ragdoll/recovery for NPCs and player characters.
- Basic NPC awareness and player-follow behavior.
- Server-authoritative Pulse Blaster and three special weapons.
- Three special weapons unlock together at 45 credited NPC eliminations.
- Purple stylized hit effects, area damage, knockdown response and destructible crate durability.
- Server-side kill attribution, leaderboard counter, DataStore load/save, retries and autosave.
- Mobile ragdoll button, keyboard R shortcut, and Roblox Tool hotbar support.
- QA agent with server report stored under ServerStorage/RagdollUniverse/Reports.

## Test report storage

- `ServerStorage/RagdollUniverse/Reports/latest.json`: complete JSON report.
- `ServerStorage/RagdollUniverse/Reports/Summary`: readable summary.
- `ServerStorage/RagdollUniverse/Reports/Results`: one JSON StringValue per test.
- `ServerStorage/RagdollUniverseTestReport`: compatibility copy.
- DataStore `RagdollUniverse_TestReports_v1`, key `latest`: persistent QA report when API access is enabled.

The folder is server-private. Inspect it in Roblox Studio Explorer under ServerStorage. The HUD and report RemoteFunction are player-facing alternatives. Enable **Game Settings → Security → Enable Studio Access to API Services** in a published private test experience to validate DataStore access.

## Known remaining work

- Additional stylized damage cosmetics beyond the purple hit effects.
- Player grab/drag mechanics.
- Automated multi-client load testing.
- Advanced NPC decision-making, expressive facial animation, vehicles, and broad environment destruction.
- Runtime tuning and performance validation across real mobile, PC and gamepad clients.

The test agent marks missing systems as `NOT_IMPLEMENTED`; it does not claim that absent features passed.

## Build

Requires Rokit and Rojo.

```sh
rokit install
rojo build default.project.json --output build/RagdollUniverse.rbxlx
```

GitHub Actions runs this build on commits to this branch and uploads the place artifact. A successful build verifies Rojo packaging, not Roblox runtime behavior.

## Release gate

This branch intentionally retains the QA NPC. Do not treat it as the public release build. After the QA report is reviewed and runtime defects are fixed, create a separate release candidate without the test agent and QA-only UI. Before public launch, test R15 physics, all controls, combat, respawn, kill attribution, unlocks, DataStore persistence, multiplayer replication, performance, and moderation.

No Universe ID, Place ID, or Roblox publishing credential is configured here. Create a separate new Ragdoll Universe experience and verify its own IDs. Never reuse identifiers or API keys from Eclipse Slayer, Collision Battlestar, or any other game. Never commit secrets to source.
