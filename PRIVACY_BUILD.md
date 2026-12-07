# Aether privacy-hardened build

This branch is based on the official Aether `1.3.1-r2` release commit `c401af30e2fbc20e566af206104fd3e23ee4da85`.

## Disabled in this build

- Aether account linking, token validation/refresh, playtime telemetry, and heartbeat traffic
- Automatic ban reports
- Aether IRC
- Discord remote control, command execution, screenshot uploads, and webhook status reporting
- Automatic update checks and installation
- Remote translation downloads
- Runtime download of the Hypixel fallback resource pack (the bundled copy is used instead)
- Third-party Bazaar/item-price API requests
- Third-party Harvest Feast API polling
- External player-skin image fetching

## Expected trade-offs

- Farming macros and local failsafe logic are intended to remain available.
- Features depending on Aether account linking, IRC, Discord, live Bazaar prices, live Feast data, online translations, or remote skin images are unavailable or use local/cached data.
- Bazaar profit displays may fall back to built-in estimates and can be inaccurate.
- Dynamic Feast selection cannot use the live third-party Feast feed.

## Build

The `Privacy build verification` GitHub Actions workflow builds and tests this branch and uploads the JAR as an artifact. It does not publish a release.

## Security scope

This is a targeted source hardening, not a formal security audit. It does not prove that every dependency or the Minecraft/Fabric runtime is free of network access or vulnerabilities. Review the source and build artifact before use.