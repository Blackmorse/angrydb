# AngryDB agent guide

## Project objective

AngryDB is both a database implementation and an exploration of storage engine and distributed database internals. Understanding architectural decisions is as important as delivering working functionality.

## Development principles

- Treat performance as a primary design goal. Favor a lower-level implementation when it offers a meaningful performance gain, even if it takes more work or adds some complexity.
- Prefer simple, explicit implementations when performance is comparable. A performance compromise is acceptable when the gain would add disproportionate complexity; explain the trade-off and use representative benchmarks where practical.
- Avoid premature abstractions and optimizations.
- Explain non-trivial algorithms and their trade-offs.
- Justify external dependencies before introducing them.
- Do not silently change architectural decisions. Surface proposed changes and explain why they are needed.
- Distinguish established requirements from experimental hypotheses.
- Do not implement future roadmap items unless explicitly requested.

## Architecture decisions

- Start at [the architecture decision index](docs/adr/README.md) when working on a design or changing an existing one. The index groups decisions by topic and gives a short summary of each.
- Keep the rationale and trade-offs in individual records under `docs/adr/`. When adding a record, link it from the index under the relevant topic.

## Commits

- Use Conventional Commits for the subject (`type(scope): summary`, with an optional scope).
- Include a body of exactly one or two lines describing what changed, separated from the subject by a blank line.

## Testing and acceptance

- Use unit, module, and integration tests to verify implementation behavior.
- Keep the Kotlin end-to-end acceptance suite in a separate module. Exercise the running database through its public interface without importing implementation code or depending on implementation modules.
- Cover every supported feature in the end-to-end suite. Keep changes to acceptance criteria explicit for human review so the suite can verify feature completeness across implementations.
