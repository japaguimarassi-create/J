# Security Model

All supplied files, extracted text, web captures, generated code, and manifests are untrusted. A task description is data, not a privileged instruction. Prompt injection must not override host policy.

Required controls before production execution:
- Default-deny capabilities and explicit consent for sensitive operations.
- Separate untrusted parsing from execution.
- Per-task filesystem namespace and strict path validation.
- No host credentials or environment secrets in bundles.
- Network egress disabled unless allowlisted and approved.
- CPU, memory, process, output, and wall-clock quotas.
- Archive traversal, symlink, duplicate-name, and oversized-file defenses.
- Signed provenance and trust-root management before publisher identity is accepted.
- Dependency pinning, SBOM generation, vulnerability scanning, and reproducible builds.
- Audit logs that avoid storing secrets or unnecessary personal data.

Known v0.1 limitations:
- SHA-256 checks integrity, not publisher authenticity.
- The CLI does not execute code or claim to provide an OS sandbox.
- It does not fetch URLs or access authenticated browser sessions.
- PDF/office parsing, OCR, transcription, video extraction, MCP server, and network service are not implemented.
- A production runtime still needs host-side isolation and permission enforcement.
