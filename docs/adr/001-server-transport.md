# 001: Use Netty for server transport

**Status:** Accepted; the initial Netty listeners are implemented.

## Context

AngryDB will run as a standalone Kotlin/JVM server. It needs its own database wire protocol and an HTTP interface so clients can also submit queries with POST requests. The networking layer should keep per-request overhead low and let us add or evolve wire formats without changing query execution.

## Decision

Use [Netty 4.2](https://netty.io/4.2/api/index.html) directly for both interfaces. Start with the JDK NIO transport and two configurable listeners in one server process: native TCP and HTTP/1.1. Initially they expose a native `ping` command and an HTTP `GET /ping` endpoint. The native binary protocol and `POST /query` are planned; both listeners will call the same query executor. Netty types will stay in the networking layer.

## Why Netty

- **Multithreaded event loops.** Each connection's I/O is assigned to an event loop, and each loop can serve many connections without a dedicated thread per socket. Multiple loops can run across CPU cores while keeping per-connection I/O serialized.
- **Composable protocol handling.** Netty's channel pipelines let us reuse the same networking stack with different handlers. We can use Netty's HTTP codec for the HTTP listener and its length-field decoder for native TCP framing. If we adopt Protocol Buffers later, its codecs can handle message serialization alongside a framing codec.
- **Control over allocations and backpressure.** Netty's `ByteBuf` can reuse memory and expose slices without copying. Channel writability and read controls let us slow down production for clients that cannot keep up, which is particularly useful for range scans.
- **Portable start with room to tune.** JDK NIO avoids a platform-specific dependency for the initial server. Netty also offers native transports such as Linux `epoll` and `io_uring` if benchmarks justify trying them.

Vert.x Core would reduce the amount of transport code we write. We chose Netty directly because explicit control over framing, buffers, and backpressure is more valuable for the native protocol.

## Trade-offs

We own the handler pipelines, buffer lifetimes, and overload behavior. Blocking storage I/O and expensive query work must run off the network event loops so they do not delay unrelated connections. Netty gives us control over transport overhead; the effect on throughput, allocation rate, and tail latency needs to be measured with AngryDB workloads.
