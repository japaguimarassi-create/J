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
