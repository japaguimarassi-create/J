# Jujutsu Craft Compatibility

## Detection
- Target mod ID: `jujutsucraft`.
- Detection is optional and guarded through Forge ModList.
- Absence of JJK must not prevent startup, item registration, combat, injuries, NPCs or vengeance datapack loading.

## Imbuement behavior
When JJK is detected and the server configuration enables it:
- Empty-hand attacks may consume cursed-energy fallback points and receive the configured cursed damage multiplier.
- Arsenal Anomaly firearms may be imbued per shot, consuming the configured amount and applying the configured damage multiplier.
- The server owns validation and resource spending; clients never decide damage or energy costs.
- The fallback pool is stored on the player and is explicitly an Arsenal Anomaly compatibility resource, not a claim to read Jujutsu Craft's private energy capability.

## Native API boundary
Jujutsu Craft's internal source/API is not assumed. Do not access guessed capability names, private fields, obfuscated methods or mutate its data. Replace the fallback with a native energy adapter only when a supported public API or documented event contract is available and tested against a named version.

## Vengeful curses
The existing vengeance pipeline remains enabled and data-driven. Datapack mappings must identify exact registered source and replacement entity IDs. The replacement must be a living entity. Safe placement uses loaded chunks only, and generated entities are marked to prevent recursive transformations. No default character mapping is guessed.
