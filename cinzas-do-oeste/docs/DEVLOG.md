# Development log

## Foundation 0.1.0
- Created the isolated Godot project structure.
- Added a procedural low-poly terrain, distant mesas, a small western settlement, vegetation, rocks, player controller, horse mounting, touch HUD, and time-of-day lighting.
- Added Android ARM64 export preset and a cloud build workflow.
- Validation status: source authored; engine import, runtime, Android export, and device performance still require CI/device verification.

## Prototype expansion
- Added autonomous idle/wander behavior for one townsperson, one deer and one rabbit.
- Added procedural walk/run motion for the player and a basic mounted-horse leg cycle.
- Added a headless smoke test covering scene creation, key entities, HUD, and mount/dismount.
- CI status: the first run stopped during obsolete Android SDK setup before importing the project. The workflow was changed to use the runner SDK and now includes the smoke test; no successful rerun has yet been observed.

## 0.3.0 playable campaign and presentation
- Added inventory, buying/selling, usable provisions, campfire rest, and sprint stamina.
- Added a four-step short main story with quest rewards and a completed-campaign state.
- Added a versioned save file with backup fallback, restoring player position, progress, inventory, world time, weather, and collected objects.
- Added dynamic weather states and a low-cost rain particle effect.
- Expanded the region with a river and a wooden bridge.
- Added quest markers, a minimap, title menu, new/continue flow, graphics quality choices, and pause actions.
- Godot 4.8 import and the expanded headless test passed; Android ARM64 debug export and artifact upload passed in GitHub Actions run #37.
- Physical installation and performance measurement on an Android handset remain outstanding.

## 0.4.0 wildlife and horse behavior
- Added wildlife flee behavior: deer and rabbits react to the player entering their fear radius and move away using lightweight state logic.
- Added a horse whistle/follow command through a mobile button and the F key for desktop testing.
- Expanded the headless smoke test to check both behaviors.
- GitHub Actions run #51 passed project import, wildlife/horse smoke tests, Android ARM64 export and artifact upload. Physical-device testing remains outstanding.
