# Technical Design Document

## Runtime
- Engine: Godot 4.8 stable.
- Language: GDScript.
- Renderer: Compatibility (OpenGL ES 3.0 on Android).
- Initial target: Android arm64-v8a.
- Main mode: offline single-player.

## Structure
- scenes/: Godot scenes.
- scripts/: gameplay and world scripts.
- docs/: design, build, licensing and validation notes.
- .github/workflows/: CI and Android export.

## Runtime modules
- game.gd: world bootstrap, procedural set dressing, camera, HUD and time-of-day.
- player_controller.gd: movement, jump, camera orbit and horse mounting.

## Performance rules
- Reuse materials and primitive meshes where possible.
- Keep geometry budgets small in the first region.
- Avoid runtime shadow casters on small props.
- Profile on physical Android devices before increasing draw distance or entity counts.
- Treat all frame-rate targets as measured acceptance criteria, not guarantees.

## Ambient actors
The first slice includes one townsperson, one deer and one rabbit. They use lightweight idle/wander state logic and terrain-height sampling. This is a local simulation, not a generative AI or full navigation system.

## Validation
A headless smoke test checks that the main scene, terrain, player, horse, ambient actors and HUD instantiate, then checks the mount/dismount cycle. It must pass in CI before the prototype is considered runtime-validated.
