# Mobile AI OS

Android agent runtime with a floating HUD, permission-gated device interaction, app-private workspaces, and a web bridge for compatible AI clients.

## Modules

- Android runtime: overlay HUD, foreground polling service, accessibility adapter, MediaProjection capture, allowlisted command executor, and app-private workspace files.
- AI Bridge Portal: Next.js portal with one-time device pairing and an MCP-compatible JSON-RPC endpoint.
- Protocol: OpenAPI contract and documented tool catalogue.
- Security: separate device and agent tokens, short-lived pairing code, user-controlled Android permissions, and a restricted command allowlist.

## Remote storage

Configure `UPSTASH_REDIS_REST_URL` and `UPSTASH_REDIS_REST_TOKEN` in Vercel before enabling device pairing. Without durable Redis storage, the portal intentionally returns `503 STORAGE_NOT_CONFIGURED`.

## Build

The full source archive accompanies the project delivery. Android APK compilation requires Android SDK 35 and Gradle 8.9 with JDK 17. The app must be tested on a physical Android device for overlay, gesture, and screen-capture behavior.

## Known boundaries

MultiSpace currently uses isolated app-private workspaces, not a second hidden Android OS. Device command transport is HTTPS polling, not WebRTC. Arbitrary shell execution is not exposed. Android permissions and app compatibility remain authoritative.