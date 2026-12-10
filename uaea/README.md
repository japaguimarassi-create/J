# UAEA — Universal AI Execution Adapter

Portable task bundles for AI hosts. This first release is a transport and verification layer, not a universal parser, browser, agent, or sandbox.

## Current scope

- Package a local file or directory into a `.uaea` bundle.
- Preserve original bytes and attach a task description.
- Record media types, sizes, SHA-256 digests, provenance metadata, and default-deny policy declarations.
- Verify integrity and safely extract a verified bundle.
- Never execute bundled code.

## Requirements

Python 3.10+; standard library only at runtime.

## Install and use

```bash
python -m pip install .
uaea pack ./input ./task.uaea --task "Inspect the supplied project"
uaea verify ./task.uaea
uaea unpack ./task.uaea ./received
```

## Security facts

Hashes detect corruption but do not authenticate a publisher. The bundle's policy metadata cannot grant permissions. The receiving host must enforce its own consent, sandbox, filesystem, network, and resource limits. No arbitrary URL fetching or authenticated browser-session access is implemented in v0.1.

See `docs/ARCHITECTURE.md`, `docs/SECURITY.md`, and `docs/RESEARCH.md`.