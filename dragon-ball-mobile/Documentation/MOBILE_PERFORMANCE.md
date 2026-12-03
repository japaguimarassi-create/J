# Mobile performance specification

## Device profiles
Profiles use RAM, GPU memory, thermal state and measured frame time. The first low-end reference is a Moto G04S-class handset.

| Profile | Goal | Policy |
|---|---:|---|
| Low | 30 FPS stable | Minimal dynamic shadows, lower render scale, short view distance, reduced effects |
| Balanced | 45–60 FPS objective | Selective shadows, normal view distance, restrained effects |
| High | 60 FPS objective | Higher render scale, additional effects, greater LOD distance |

The current code uses a first-pass RAM/GPU-memory heuristic. It is not a benchmark or FPS guarantee.

## Rendering
- Unity 6.3 LTS with URP; mobile Forward renderer as baseline.
- Bake lighting for static environment regions.
- Limit dynamic shadows to nearby important characters.
- No dependency on ray tracing, Nanite or Lumen.
- Use LOD, frustum/occlusion culling and GPU instancing.
- Use static batching only where profiling shows benefit.
- Avoid full-screen post-processing on Low.
- Validate shader stripping, draw calls and build size.

## Geometry and materials
Initial budgets are targets, not universal limits:
- Main close-up character: 15k–25k triangles at LOD0.
- Character LOD1: 8k–12k.
- Character LOD2: 2k–5k.
- Common NPC: 5k–12k at LOD0.
- Character textures: 512–1024 pixels for the first slice.
- Prefer shared materials, atlases and trim sheets.
- Use simplified collision meshes; never use dense render meshes as gameplay colliders.

## Textures
- ASTC on devices with verified support.
- ETC2 fallback for broad GLES3 compatibility.
- Mipmaps for 3D assets.
- No 4K textures in the first Android build.
- Pack material masks into channels where useful.

## Runtime
- Pool projectiles, hit effects, debris and recurring NPCs.
- Avoid per-frame LINQ, string formatting and managed allocations in combat.
- Use non-allocating physics queries in hot paths.
- Stream regions asynchronously and release unused references.
- Track managed heap, native memory, texture memory and APK size.

## Thermal adaptation

Unity 6.3 integrates Adaptive Performance as an Editor feature. Enable it in Project Settings → Adaptive Performance and select the Android provider for real thermal/performance signals. The project must verify the provider and enabled state on the target devices; a static RAM/GPU heuristic alone is not thermal adaptation.

Apply thresholds, hysteresis and cooldown windows. Degrade in order: post-processing, particle count/resolution, shadow distance, render scale, distant NPC update frequency, then target FPS.

## Validation
Run repeatable scenes for at least 30 minutes on the reference device and one higher-tier Android device. Log average, 1% low and worst frame time; CPU/GPU time; memory; thermal state; battery drain; loading spikes and missed region preloads.
