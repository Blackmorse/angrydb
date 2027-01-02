# AngryDB

AngryDB is a new project with the goal of building a distributed, aggregation-native NoSQL database. It will store sorted key-value data for real-time serving and maintain aggregate state incrementally as new data arrives.

**Status:** Early-stage research and development. The features and architecture below describe the intended design.

## Run the server

```sh
devbox run -- ./gradlew run
```

The HTTP listener defaults to port `7676`; `GET /ping` returns `Ok`. The native
TCP listener defaults to port `6767`; send the four ASCII bytes `ping` without a
terminator. The server replies with `Ok` and closes the connection.
An HTTP/1.x request sent to the native port with a standard HTTP method gets
`400 Bad Request` with a message pointing to the HTTP port.

To override either port, pass a properties file with
`devbox run -- ./gradlew run --args=server.properties`. For example:

```properties
server.port=9000
server.httpPort=9001
```

Run the unit tests with `devbox run -- ./gradlew test`.

## Motivation

AngryDB starts from a gap in the database market: there is no clear fit for workloads that need efficient point lookups and ordered range scans together with native incremental aggregation. The aim is to update aggregate state as data arrives so serving queries can read pre-aggregated results by key without rescanning the underlying events.

Apache Accumulo, ClickHouse, StarRocks, and RocksDB each cover part of that workload. See [Database comparisons](docs/database-comparisons.md) for where they overlap with AngryDB and where their trade-offs differ.

## Goals

- **Learn by doing.** Explore storage engine and distributed database internals, and learn how to build a database with agents while retaining a hands-on understanding of the design and choosing what to delegate.
- Serve efficient point lookups and sorted range scans.
- Support mergeable aggregate states as a native database feature.
- Aggregate incrementally during ingestion and compaction.
- Support configurable row-oriented, columnar, and hybrid physical storage layouts.
- Build toward shared-nothing distribution, starting with a local SSD-backed storage engine designed around node-local storage.

## Planned architecture

The storage engine keeps keys ordered for point lookups and range scans. Values can represent mergeable aggregate states. For example, an average can be stored as a sum and a count so partial states can be combined without retaining or rereading individual events. Ingestion can fold new contributions into partial states, and compaction can consolidate states for the same key. Lookup results should be independent of when compaction runs.

The physical layout is intended to be configurable: row-oriented storage can suit whole-value reads, columnar storage can suit scans that read a subset of fields, and hybrid layouts can combine the two. These are design goals; the layout trade-offs will need to be tested against real workloads.

The first stage targets a storage engine backed by local SSDs. The longer-term distributed design is shared-nothing: nodes own their storage, and the database manages data placement across them without relying on a shared filesystem.

## Implementation and testing

AngryDB will be written in Kotlin and target the latest JVM; the initial target is JVM 25. Performance-critical code may be written in Java where measurements justify it.

Unit, module, and integration tests will cover the implementation. A separate end-to-end test module, also written in Kotlin, will exercise the running database through its public interface. It will neither import database implementation code nor depend on database implementation modules.

The end-to-end suite is intended to cover every supported feature and serve as the project's acceptance criteria. A human should oversee and review those criteria. Together with documentation of external behavior and architectural decisions, the suite should give an agent a way to verify correctness and feature completeness if JVM-specific limits or other constraints make a rewrite in another language worthwhile.
