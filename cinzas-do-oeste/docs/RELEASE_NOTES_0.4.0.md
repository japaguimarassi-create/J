# Cinzas do Oeste 0.4.0 — Release notes

## New behavior
- Whistle to call the horse when it is away. Android uses the CHAMAR CAVALO button; desktop testing uses F.
- Deer and rabbits flee when the player gets close.
- Existing horse mount/dismount, campaign, inventory, trade, weather, minimap, settings and save systems remain included.

## Verification
The headless smoke test now checks wildlife flee behavior and horse whistle-follow in addition to the existing campaign and save systems. The Android ARM64 build must complete successfully before this release is considered exported.

## Limitations
This remains a compact playable Android vertical slice. Large-scale world content, professional character/horse animation rigs, authored audio, device performance profiling and physical-device QA remain future work.