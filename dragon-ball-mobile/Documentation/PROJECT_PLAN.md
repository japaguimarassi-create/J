# Mobile-first project plan

## Product
A third-person 3D action RPG with semi-open connected regions, aerial and ground combat, deep character progression and persistent alternate-history branches. Android is the first shipping target.

## Milestones
0. Repository and build foundation: isolated branch, Unity 6.3 LTS, URP, Android ARM64 pipeline, secrets and artifacts.
1. Mobile graybox: touch movement, attack, Ki, flight, camera, device profiles and first physical-device APK.
2. Tripo asset pipeline: generation, polling, immediate download, backup, review, retopology, UV/PBR, rig-check, rigging and retargeting.
3. Character framework: races, modular appearance, stats, skills, equipment, transformations and shared skeleton conventions.
4. Combat vertical slice: ground melee, aerial combat, Ki, lock-on, defense, evasion, hit confirmation and boss AI.
5. Semi-open Earth region: modular terrain, streaming cells, flight-aware preloading, NPCs, points of interest and side activities.
6. Timeline engine: event-sourced world state, prerequisites, consequences, independent branches, save isolation and contradiction checks.
7. Content expansion: planets, characters, techniques, arcs and separately identified continuities.

## Current delivery status

- Foundation: repository isolation, Unity version pinning, project manifest, runtime bootstrap, Android build entry point and CI validation are present.
- First mobile gameplay slice: movement, orbit camera, flight, guard, melee damage, Ki projectiles, enemy AI, mission objective, experience, respawn and backup-backed saves are implemented in source.
- Continuity: event prerequisites, flags, event records, forks and save/recovery are implemented; the first mission records completion and offers two persistent aftermath branches.
- Art pipeline: an original stylized humanoid fighter model with separate parts and a basic skeleton was generated and saved in the model workspace. Unity glTFast and the prefab postprocessor are wired, but the GLB binary has not been imported/committed into the repository. No finished animation clips, enemy models or environment art are included. Tripo generation remains manual and requires a user key.
- Not implemented yet: full story, playable roster/races, transformations, inventory/equipment, lock-on, finished animation/audio, multiple regions/planets, world streaming, online features and production UI.
- Verification: Python tests and structural checks can run in CI. A Unity Editor compile, Android ARM64 APK build and Moto/physical-device playtest have not yet been verified in this environment. The APK job remains dependent on the repository UNITY_LICENSE secret.

## Acceptance gates
A milestone is not complete only because code compiles. It must pass functional, memory and device tests.

Alpha requires:
- Install and cold-start on a physical Android ARM64 device.
- Complete a mission.
- Save, close, reopen and restore the same state.
- Keep flight and camera controllable.
- Avoid stuck combat inputs.
- Survive a 30-minute reference-device session without blocking crashes.
- Log measured performance rather than assuming FPS.

The first APK is a vertical slice, not the entire saga collection.
