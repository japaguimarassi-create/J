# Ragdoll Universe

An independent Roblox sandbox project focused on articulated characters, physical interactions, and expandable NPC simulation.

## Current milestone: Alpha foundation

Included:
- Procedurally generated test arena.
- R15 grey humanoid NPCs.
- Server-side ragdoll and recovery toggle through ProximityPrompt.
- Basic NPC awareness and follow behavior.
- Mobile-friendly interaction prompts and a compact HUD.
- Rojo project structure and automated place-file build.

Not included yet:
- Advanced neural NPC policy, facial animation, body-condition simulation, medical equipment, weapons, vehicles, and full environmental destruction. These are planned modules and will be implemented in later milestones.

## Project safety and authority

- NPC state, ragdoll transitions, and world setup run on the server.
- Client UI is informational; it does not decide authoritative physics state.
- Weapons and medical devices, when added, will use fictional game-only effects and abstract state values.
- No real-world medical procedures, drug dosages, or firearm operation are modeled.

## Build

Requires Rokit and Rojo.

```sh
rokit install
rojo build default.project.json --output build/RagdollUniverse.rbxlx
```

Open the generated place file in Roblox Studio to run and validate it. Studio is required for visual gameplay testing and the initial creation/publication of a new Roblox experience.

## Roblox publishing

This repository branch is not connected to any existing Roblox Place ID. Do not add an existing game's IDs or API key. A new experience must first be created under the intended Roblox account; its newly issued Universe ID and starting Place ID can then be added to a dedicated deployment workflow. API keys belong in GitHub Actions Secrets, never in source files.

## Branch isolation

This project lives on `ragdoll-universe/alpha`. The repository's `main` branch and other Roblox projects are not modified by this project.
