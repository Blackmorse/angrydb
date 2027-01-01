# AngryDB agent guide

## Project objective

AngryDB is both a database implementation and an exploration of storage engine and distributed database internals. Understanding architectural decisions is as important as delivering working functionality.

## Development principles

- Prefer simple, explicit implementations.
- Avoid premature abstractions and optimizations.
- Explain non-trivial algorithms and their trade-offs.
- Justify external dependencies before introducing them.
- Do not silently change architectural decisions. Surface proposed changes and explain why they are needed.
- Distinguish established requirements from experimental hypotheses.
- Do not implement future roadmap items unless explicitly requested.

## Testing and acceptance

- Use unit, module, and integration tests to verify implementation behavior.
- Keep the Kotlin end-to-end acceptance suite in a separate module. Exercise the running database through its public interface without importing implementation code or depending on implementation modules.
- Cover every supported feature in the end-to-end suite. Keep changes to acceptance criteria explicit for human review so the suite can verify feature completeness across implementations.
