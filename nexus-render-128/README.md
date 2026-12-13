# NEXUS RENDER 128

Independent client-side rendering and performance project for Minecraft Java 1.20.1 + Forge 47.2.0.

## Targets

- Windows, Linux and macOS through the standard Forge client.
- Android through compatible Java 17 Minecraft launchers such as PojavLauncher, subject to the device's OpenGL driver and memory limits.
- No cloud account, external API, Tensor Core or NVIDIA-only dependency.

## What “128-bit” means

The 128-bit target refers to an RGBA32F render surface: four 32-bit floating-point color channels per pixel (128 bits per pixel). It does not convert Java, the CPU, Minecraft or the operating system into a 128-bit architecture. RGBA32F surfaces consume substantially more memory and bandwidth than RGBA8; they are optional experimental precision targets, not a default mobile setting.

## Current alpha scope

- Forge mod entrypoint and client configuration.
- In-game control panel.
- HUD with FPS, active profile and OpenGL capability diagnostics.
- Quality, Balanced, Performance and Mobile presets.
- Optional distance-based living-entity render culling.
- Experimental GLSL temporal reconstruction shader source.
- GitHub Actions build pipeline.

The temporal shader source is a research foundation. It is not yet wired into Minecraft's final framebuffer, and this alpha does not claim DLSS-equivalent neural reconstruction, AI frame generation, ray tracing or a guaranteed FPS increase. Those require deeper renderer integration and device-specific validation.

## Controls

| Key | Action |
| --- | --- |
| O | Toggle HUD |
| K | Open NEXUS control panel |
| P | Cycle profile |

The controls can be rebound in Minecraft's Controls menu.

## Build

Requirements: Java 17 and Gradle 8.1.1.

```bash
gradle --no-daemon build
```

The mod jar is written to `build/libs/`. GitHub Actions runs the same build and publishes the jar as a workflow artifact.

## Android notes

Use the Forge 1.20.1 profile and Java 17. Start with the Mobile profile, disable visual experiments and leave entity culling off if distant mobs must remain visible. OpenGL feature support varies by device; the HUD capability line is diagnostic, not a compatibility guarantee.

## Roadmap

1. Hook the reconstruction pass into a managed scene framebuffer.
2. Add temporal history buffers, depth rejection and camera-jitter handling.
3. Implement adaptive render scale with frame-time hysteresis.
4. Add asynchronous chunk and entity visibility scheduling without changing game simulation.
5. Implement RGBA16F and RGBA32F render-target allocation with safe fallbacks.
6. Add device profiles and automated desktop/mobile compatibility tests.

## License

MIT. See [LICENSE](LICENSE).
