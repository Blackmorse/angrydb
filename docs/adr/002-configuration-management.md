# 002: Use Hoplite for configuration management

**Status:** Accepted; startup configuration is implemented.

## Context

The AngryDB server needs to load configuration at startup and give its components typed settings. Some settings will be useful to change without restarting the server.

## Decision

Use [Hoplite](https://github.com/sksamuel/hoplite) to load server configuration into Kotlin data classes. The initial implementation will load configuration once at startup. Runtime changes will require a restart.

## Why Hoplite

Hoplite is designed for Kotlin and maps configuration directly to data classes. This avoids writing and maintaining custom binding code and provides clear startup errors for missing required values or values that cannot be converted to the expected type.

Hoplite's optional [`hoplite-watch` module](https://github.com/sksamuel/hoplite#reloadable-config) can reload configuration when a watcher triggers and notify subscribers. AngryDB will use this capability later to apply changes to selected settings without a restart.

## Trade-offs

Hoplite adds a dependency, but it saves us from maintaining our own configuration binding and reload machinery. The watch module is deferred until we implement runtime reloads. At that point, AngryDB will explicitly define which settings can change live and how their components apply the changes; other settings will still require a restart.
