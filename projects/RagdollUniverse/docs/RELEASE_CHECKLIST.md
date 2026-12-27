# Ragdoll Universe — Release Checklist

## Current build target

- Version: 0.4.0-alpha
- Branch: ragdoll-universe/alpha
- Status: playable vertical slice under development; not approved for public release.

## Implemented in source

- Server-generated enclosed arena, spawn, cover, pillars and destructible physics crates.
- Eight R15 NPC dummies with grey appearance, touch/gamepad/keyboard ragdoll interaction and automatic respawn.
- R15 ragdoll preparation/recovery for NPCs and player characters, including ragdoll-on-death.
- Server-authoritative camera-aimed weapons with server cooldown/range checks.
- Starter Pulse Blaster and three special weapons unlocked at 45 NPC eliminations.
- Purple stylized impact/splatter visuals, area damage, and destructible crate durability.
- Server-side kill attribution, leaderstats, DataStore load/save with retry and autosave.
- Mobile HUD, aim reticle, ragdoll touch button, keyboard/gamepad shortcuts and Roblox tool hotbar support.
- Server-created NPC drag prompts and AlignPosition/AlignOrientation constraints.
- QA NPC and structured server report retained on this test branch.

## Required before public release

1. Run the place in Roblox Studio with a private test Universe.
2. Validate all R15 constraints on live server physics; test ragdoll/recovery and ragdoll-on-death repeatedly.
3. Test mobile touch controls, PC keyboard/mouse, and gamepad.
4. Test camera aiming, weapon cooldown, line of sight, damage, NPC respawn, kill credit, and all unlocks.
5. Test dragging living ragdolls and dead ragdoll bodies, release behavior, and cleanup when the player or NPC respawns.
6. Test DataStore with API Services enabled; test save/load across separate sessions.
7. Run a multi-client server test and measure server frame time, physics ownership and network replication.
8. Review the server QA report and fix every FAIL. Keep NOT_IMPLEMENTED checks visible until their runtime tests are completed.
9. After QA approval, create a separate release branch/build that excludes the test agent and report-only HUD.
10. Create a new Roblox experience and verify its own Universe ID and Place ID. Never reuse another game's identifiers.
11. Publish privately first, run a final smoke test, then publish publicly.

## Validation boundary

GitHub Actions validates JSON, compiles Luau source with the official Luau compiler, and produces a Rojo place artifact. It cannot prove Roblox physics, live network behavior, DataStore permissions, moderation readiness, or publication success. A successful build is not a substitute for Studio runtime QA.
