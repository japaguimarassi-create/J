# Ragdoll Universe — Release Checklist

## Current build target

- Version: 0.3.0-alpha
- Branch: ragdoll-universe/alpha
- Status: playable vertical slice under development; not approved for public release.

## Implemented in source

- Server-generated enclosed arena, spawn, cover, pillars and destructible physics crates.
- Eight R15 NPC dummies with grey appearance, touch/gamepad/keyboard ragdoll interaction and automatic respawn.
- R15 ragdoll preparation and recovery for NPCs and player characters.
- Server-authoritative hitscan weapons with server cooldown/range checks.
- Starter Pulse Blaster and three special weapons unlocked at 45 NPC eliminations.
- Purple stylized impact visuals, area damage, and destructible crate durability.
- Server-side kill attribution, leaderstats, DataStore load/save with retry and autosave.
- Mobile HUD, ragdoll touch button, keyboard R shortcut and Roblox tool hotbar support.
- QA NPC and structured server report retained on this test branch.

## Required before public release

1. Run the place in Roblox Studio with a private test Universe.
2. Validate all R15 constraints on live server physics; test ragdoll/recovery repeatedly.
3. Test mobile touch controls, PC keyboard/mouse, and gamepad.
4. Test weapon cooldown, line of sight, damage, NPC respawn, kill credit, and all unlocks.
5. Test DataStore with API Services enabled; test save/load across separate sessions.
6. Run a multi-client server test and measure server frame time, physics ownership and network replication.
7. Review the server QA report and fix every FAIL. Keep NOT_IMPLEMENTED checks visible until their feature exists.
8. After QA approval, create a separate release branch/build that excludes the test agent and report-only HUD.
9. Create a new Roblox experience and verify its own Universe ID and Place ID. Never reuse another game's identifiers.
10. Publish privately first, run a final smoke test, then publish publicly.

## Validation boundary

GitHub Actions can validate project structure and produce a Rojo place artifact. It cannot prove Roblox physics, live network behavior, DataStore permissions, moderation readiness, or publication success. A successful CI build is not a substitute for Studio runtime QA.
