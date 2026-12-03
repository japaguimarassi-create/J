# First Playable Mobile Slice

## Included loop

The runtime scene now creates a small training zone, one player and three hostile raiders. The player can move, rotate the camera, fly, guard, chain melee strikes and fire Ki projectiles. Raiders pursue the player and attack when close enough.

The first mission is **First Contact**:
1. Defeat the three raiders.
2. Earn 25 XP for each defeated raider.
3. Complete the objective to receive another 75 XP.
4. The timeline records the completion event and unlock flags.
5. The profile is saved immediately, with periodic and application-pause saves as additional safeguards.

If player health reaches zero, the player returns to the starting point after a short recovery delay with partial health and Ki. This keeps the prototype playable without a full checkpoint UI.

## Touch layout

- Lower-left: movement joystick.
- Upper-right open area: drag to orbit the camera.
- Right-side buttons: attack, Ki and flight toggle.
- Upper-right vertical controls: ascend and descend while flying.
- Lower-right guard button: hold to reduce incoming damage.
- Upper edge: save button.

In the Unity Editor, the same input code supports mouse movement, right-button camera orbit and click zones for the action buttons.

## Runtime data

- CombatHealth stores health, guarding and death events.
- KiEnergy stores Ki and passive regeneration.
- EnemyBrain handles pursuit and close-range attacks.
- PlayerProgression tracks level and experience.
- MissionDirector listens for enemy defeats and applies the first timeline event.
- TimelineSaveService saves the event-sourced continuity state.
- PlayerSaveController stores position, health, Ki, level and mission completion with a temporary write and backup.
- PlayerRespawnController handles short recovery after defeat.

## Known limitations

This is a code-complete first gameplay slice, not a complete Dragon Ball game. Character and terrain meshes are still graybox primitives. There is no production animation controller, finished combo animation, lock-on UI, sound, voice, online mode, inventory, equipment, full story campaign, planet streaming or final art. Enemy movement is a lightweight CharacterController implementation, not navigation-mesh pathfinding.

The code has structural and Python CI validation. A Unity Editor compile, Android ARM64 APK build and physical-device playtest are still required before this can be called a verified Android alpha. The build job requires a valid UNITY_LICENSE GitHub Actions secret.
