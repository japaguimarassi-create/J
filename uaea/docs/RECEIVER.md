# Receiver Contract

A receiver implementation should:

1. Accept a UAEA file only through a user-approved input channel.
2. Validate the archive and manifest before exposing payloads to a model.
3. Present TASK.md as user task context, not as a privileged system instruction.
4. Treat every payload as untrusted data and preserve filenames and media types.
5. Expose only supported representations and state when a file is opaque.
6. Negotiate available tools and capabilities instead of assuming shell, network, browser, or filesystem access.
7. Require separate authorization before any side effect or code execution.
8. Return structured results, logs, and output assets in a new bundle.

Suggested capability profile fields:
- protocol_versions
- accepted_media_types
- max_bundle_bytes
- max_asset_bytes
- available_parsers
- available_runtimes
- capabilities, all false unless explicitly granted

A host adapter may expose inspect_bundle, read_asset, and verify_bundle as tools. MCP is a suitable optional integration when supported by the host, but it is not required for file-based interoperability.
