# Architecture decision records

This index links all recorded AngryDB architecture decisions by topic. Each entry gives a short summary; the linked record explains the decision, rationale, and trade-offs.

## Networking

- [001: Server transport](001-server-transport.md) — Use Netty for the native TCP protocol and HTTP query endpoint.

## Configuration

- [002: Configuration management](002-configuration-management.md) — Use Hoplite to load typed Kotlin configuration at startup, with reloads planned for selected settings.
