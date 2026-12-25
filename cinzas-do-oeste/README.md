# Cinzas do Oeste — 0.4.0

Original western exploration adventure for Android, built with Godot 4.8 Standard and GDScript. The game uses original procedural geometry and does not reuse Red Dead Redemption characters, story, maps, music, or proprietary assets.

## Included in this playable build
- Third-person player controller with walk, sprint, jump, stamina and mobile touch controls.
- Procedural low-poly terrain, western settlement, distant mesas, river surface and traversable wooden bridge.
- Procedural town characters, a deer and a rabbit that flee when approached, herb patches, supply crates and campfire.
- Mountable horse with ride, dismount, whistle and follow command (button or F key).
- Main story campaign: meet Sheriff Elias, collect three supply crates, deliver them to Prospector Tomás, and take his letter to the station agent.
- Inventory, item use, shop purchases and herb sales.
- Day/night clock, changing clear/cloudy/fog/rain weather, and low-cost rain particles.
- Main menu, continue/new journey, pause menu, graphics quality controls and a minimap.
- Versioned local save file with backup copy.
- Android ARM64 export and GitHub Actions build pipeline.

## Controls
- Android: landscape orientation; directional pad to move; CORRER to sprint; PULAR to jump; MONTAR/DESCER near the horse; INTERAGIR near a character or object; MOCHILA for inventory; MENU for save, load and settings; drag the right side of the screen to orbit the camera.
- Desktop test: WASD, Shift, Space, E, F to whistle/call the horse, right mouse drag.

## Build and test
Open this folder with Godot 4.8. The GitHub Actions workflow imports the project, runs tests/smoke_test.gd, exports the Android debug APK and uploads it as an artifact.

## Current validation
- Godot headless project import: passed.
- Automated smoke test: passed for scene creation, NPCs, wildlife flee behavior, horse mounting/whistle-follow, inventory, shop transactions, full short campaign, weather and save/load.
- Android ARM64 debug APK export: passed.
- APK structure and lib/arm64-v8a/libgodot_android.so: checked.
- Physical installation and performance on target Android hardware: not yet verified.

## Known scope limits
This is a compact playable campaign / vertical slice, not a full-scale Red Dead Redemption 2-sized production. The current world is a small region built from procedural geometry. It still needs professional character/animal models and rigs, expanded animation sets, more regions and quests, authored sound/music, additional accessibility work, device profiling, and physical-device QA before a final release.
