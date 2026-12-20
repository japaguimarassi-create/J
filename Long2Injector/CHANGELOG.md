# Changelog

## 1.1.1 — development branch
- Created Forge 1.20.1 / Forge 47.2.0 project.
- Added immutable two-word 128-bit representation.
- Added checked signed and unsigned arithmetic.
- Added a native 64×64→128 multiplication path using Math.multiplyHigh.
- Added bounded, read-only startup discovery for init-like methods.
- Added runtime sidecar binding and third-party adapter contract.
- Added NBT persistence helpers and in-game configuration screen.
- Fixed weak identity sidecar lookup so temporary lookup references are never enqueued for cleanup.
- Added JUnit numeric regression suite and GitHub Actions build workflow.
