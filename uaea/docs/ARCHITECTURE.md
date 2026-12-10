# UAEA Architecture

UAEA is an interchange protocol plus adapters and optional runtimes. It does not assume every AI exposes a filesystem, shell, network, browser, or executable runtime.

## Layers

1. Ingress adapters accept files, directories, text, and later exported browser/media sources.
2. Normalization preserves original bytes and adds derived text, thumbnails, transcripts, DOM snapshots, or structured data without silently replacing source material.
3. Bundle core stores a versioned manifest, payload assets, task intent, provenance, hashes, and resource limits.
4. Policy engine classifies untrusted content and declares requested capabilities; it cannot grant permissions.
5. Transport uses files, object storage, or protocol-native resource transfer.
6. Receiver bridge maps bundles into the host's supported tools, resources, or file interface.
7. Optional execution backends use WASI/WebAssembly for portable constrained components and OCI containers for workloads needing a Linux userland.
8. Audit verifies integrity, provenance, policy decisions, resource accounting, and conformance.

## Bundle v0.1

- ZIP container.
- Required entries: manifest.json and TASK.md.
- User content under payload/.
- Format identifier uaea.bundle/0.1.
- Limits: 500 files, 20 MiB per file, 100 MiB total payload, 120 MiB compressed archive.
- SHA-256 digest and media type per payload.
- Default policy: never automatic execution, no network, bundle-only filesystem.

## Capability negotiation

Receivers publish protocol versions, accepted media types, size limits, parsers, runtimes, and capabilities. Senders choose a compatible representation. Unsupported features remain opaque assets rather than being discarded.

## Execution

The host, not the bundle, decides whether code runs. Network access is disabled by default; filesystem access is restricted to a per-task workspace; secrets must never be copied into bundles.

MCP is an optional integration surface, WASI is a portable constrained runtime target, and OCI is a packaging/distribution format. None of them alone makes every task safe or universally executable.
