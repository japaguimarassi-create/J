# Research Notes and Design Decisions

Research snapshot: 2026-12-10.

## Verified design facts

- MCP standardizes how AI hosts connect to tools and contextual resources. It is an integration surface, not a sandbox or a universal file format.
- WebAssembly is a portable low-level execution format. WASI uses capability-oriented interfaces for external resources, making it a strong option for constrained portable components, not every workload.
- OCI standardizes container image manifests, indexes, filesystem layers, and configuration. OCI packaging does not itself guarantee safe execution; runtime isolation remains critical.
- SLSA provenance describes where, when, and how software artifacts were produced. It is useful for later attestations, not a replacement for runtime isolation.

## Revised decisions

1. Preserve original bytes and add derived representations instead of converting everything into a single language.
2. Use a neutral bundle contract, then negotiate the best supported representation for each receiver.
3. Keep MCP optional; do not make it the bundle format or execution engine.
4. Do not fetch arbitrary URLs in v0.1. A safe browser adapter must handle authentication boundaries, SSRF, redirects, private IPs, DNS rebinding, response limits, and user consent.
5. Separate parsing from execution. OCR, PDF extraction, and media processing produce data; they do not execute content.
6. SHA-256 checks integrity, not publisher identity. Signed manifests and trust roots are future work.
7. “Any AI” requires a receiver-side integration. A portable format cannot make a closed host accept files or expose tools automatically.

## Primary references

- MCP: https://modelcontextprotocol.io/specification/
- WebAssembly: https://www.w3.org/TR/wasm-core/
- WASI design principles: https://github.com/WebAssembly/WASI/blob/main/docs/DesignPrinciples.md
- Wasmtime: https://docs.wasmtime.dev/
- OCI image format: https://github.com/opencontainers/image-spec
- OCI distribution: https://github.com/opencontainers/distribution-spec
- SLSA provenance: https://slsa.dev/spec/v1.2/build-provenance
