# Ragdoll Universe

Independent Roblox ragdoll sandbox project. This branch is a test build and is not published or connected to another experience.

## Alpha 0.2 test build

Included:
- Procedurally generated enclosed arena, spawn point, test platform and movable physics crates.
- Grey R15 NPC population with server-side interaction prompts.
- Server-side ragdoll/recovery using BallSocketConstraints, joint-specific angular limits, neck safety, and restoration of original part collision settings.
- Basic NPC awareness and follow behavior.
- Mobile-oriented HUD and ProximityPrompt interactions.
- Automated server test NPC with a diagnostic scanner prop.
- Automated checks for arena setup, spawn, physics crates, NPC rig, touch prompt, ragdoll entry/recovery, health preservation, collision restoration, and test-agent movement.
- Full test report shown in the game UI and server Output; report is also written to ServerStorage and to DataStore when Roblox API access is enabled.

## Test report persistence

The server stores the report in a structured folder for the current server session:
- `ServerStorage/RagdollUniverse/Reports/latest.json`: complete JSON report.
- `ServerStorage/RagdollUniverse/Reports/Summary`: readable completion summary.
- `ServerStorage/RagdollUniverse/Reports/Results`: one JSON StringValue per individual check.
- `ServerStorage/RagdollUniverseTestReport`: compatibility copy of the complete JSON report.
- DataStore `RagdollUniverse_TestReports_v1`, key `latest`: persistent copy for later retrieval when API access is enabled.

The folder is created by the server test agent automatically. It is visible to the server in Roblox Studio's Explorer under ServerStorage, but it is not directly readable by a player client. The in-game HUD and report RemoteFunction are the player-facing read paths. Roblox does not provide a built-in general-purpose QA bot that can replace a scripted test agent; this NPC is the project's own server-side test bot.

For Studio testing, publish a private test experience and enable **Game Settings → Security → Enable Studio Access to API Services**. DataStore calls can fail in an unpublished place or when API access is disabled; this is recorded as a test failure. The HUD keeps the report visible after completion, and the server Output contains each check.

The assistant cannot directly read a live Roblox server, Studio Output, or a private Roblox DataStore from this GitHub repository. To review the actual run, the report must be made available in the conversation (for example, as copied report text or an exported file). A short message saying the test ended does not transmit the server's private runtime data.

## Explicitly not implemented yet

The test agent reports these as `NOT_IMPLEMENTED`, never as passing:
- Player weapon system and starter equipment.
- Purple impact particles and stylized non-graphic gore cosmetics.
- NPC elimination counter and the 45-elimination unlock path for up to three special weapons.
- Player grab/drag mechanics.
- Multiplayer load/stress testing with multiple real clients.
- Advanced neural NPC behavior, facial animation, body-condition simulation, vehicles, and full environmental destruction.

## Build

Requires Rokit and Rojo.

```sh
rokit install
rojo build default.project.json --output build/RagdollUniverse.rbxlx
```

Open the generated place in Roblox Studio to run the server tests. Roblox Studio is required for actual physics validation and publication. GitHub source checks do not substitute for a Roblox runtime test.

## Publishing and isolation

This branch is `ragdoll-universe/alpha`. It is a new independent project and must receive its own Universe ID and Place ID after a new Roblox experience is created. Do not reuse IDs or API keys from Eclipse Slayer, Collision Battlestar, or any other experience. Secrets must never be committed to source.

The test NPC is intentionally retained in this test build. It must only be removed after the report has been reviewed and fixes have been validated.
