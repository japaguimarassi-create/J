# Long² Injector

Target: Minecraft 1.20.1 · Forge 47.2.0 · Java 17.

This directory contains the Forge mod project. The selected operating profile is **compatible / both**:
- startup discovery inspects installed mod class files and reports methods with names containing `init`, along with long-valued signatures, fields and arithmetic instructions;
- runtime adapters widen explicitly selected primitive-long fields using a 128-bit sidecar while mirroring the low word for legacy code.

## Important JVM boundary

A JVM `long` remains 64-bit. A general-purpose replacement of every `long` or every `init` method would invalidate bytecode descriptors, stack frames, method contracts, persistence and network formats. The scanner is discovery-only; it does not claim to rewrite arbitrary methods. Integrations must opt in and route arithmetic through the Long128 API.

## Build

Use JDK 17 and Gradle 8.8:
```sh
gradle clean test build
```
The output JAR is in `build/libs/`.

## Current engineering priorities

1. Keep the 128-bit arithmetic bit-exact (signed and unsigned).
2. Keep sidecar references weak and identity-based without losing live entries.
3. Keep startup scan read-only, bounded and diagnosable.
4. Add integration adapters only when a target mod's version and data lifecycle are known.
5. Verify Forge compilation and dedicated-server/client startup in CI before calling a build release-ready.

See `INTEGRATION.md` and `VALIDATION.md` for extension and test boundaries.