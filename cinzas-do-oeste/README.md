# Cinzas do Oeste

Original western third-person open-world prototype for Android, built with Godot 4.8 and GDScript.

## Current foundation
- Procedural low-poly terrain and distant mesas.
- Small western settlement with original primitive geometry.
- Controllable third-person character.
- Mountable horse prototype.
- Procedural vegetation and rocks.
- A wandering townsperson, deer and rabbit with lightweight ambient state logic.
- Procedural walk/run gait for the player and a mounted-horse gait.
- Landscape touch controls and desktop keyboard controls.
- Basic time-of-day lighting.

## Controls
- Desktop: WASD to move, Shift to sprint, Space to jump, right mouse drag to orbit the camera, and the on-screen MONTAR button to mount/dismount.
- Android: use the directional pad, CORRER, PULAR, and MONTAR buttons; drag the right side of the screen to orbit the camera.

## Build
Open this folder in Godot 4.8. For an automated Android debug APK, run the Android Debug APK workflow in GitHub Actions.

## Project status
Foundation sources and a headless smoke test are committed. Runtime import, smoke-test execution, Android export, and physical-device performance remain unverified until a successful workflow and device test.
