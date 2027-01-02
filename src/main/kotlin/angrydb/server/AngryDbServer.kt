package angrydb.server

import angrydb.config.ServerConfig
import io.netty.bootstrap.ServerBootstrap
import io.netty.channel.Channel
import io.netty.channel.ChannelInitializer
import io.netty.channel.ChannelPipeline
import io.netty.channel.MultiThreadIoEventLoopGroup
import io.netty.channel.nio.NioIoHandler
import io.netty.channel.socket.SocketChannel
import io.netty.channel.socket.nio.NioServerSocketChannel
import java.net.InetSocketAddress
import java.util.concurrent.TimeUnit

internal class AngryDbServer private constructor(
    private val nativeListener: Channel,
    private val httpListener: Channel,
    private val acceptors: MultiThreadIoEventLoopGroup,
    private val workers: MultiThreadIoEventLoopGroup,
) : AutoCloseable {
    fun awaitClose() {
        nativeListener.closeFuture().sync()
    }

    override fun close() {
        nativeListener.close()
        httpListener.close()
        shutdown(acceptors, workers)
    }

    companion object {
        fun start(config: ServerConfig): AngryDbServer {
            val ioHandler = NioIoHandler.newFactory()
            val acceptors = MultiThreadIoEventLoopGroup(1, ioHandler)
            val workers = MultiThreadIoEventLoopGroup(ioHandler)

            try {
                val httpListener = bind(config.httpPort, acceptors, workers, ::configureHttpPing)
                val httpPort = (httpListener.localAddress() as InetSocketAddress).port
                val nativeListener = bind(config.port, acceptors, workers) { configureNativePing(it, httpPort) }
                return AngryDbServer(nativeListener, httpListener, acceptors, workers)
            } catch (failure: Throwable) {
                shutdown(acceptors, workers)
                throw failure
            }
        }

        private fun bind(
            port: Int,
            acceptors: MultiThreadIoEventLoopGroup,
            workers: MultiThreadIoEventLoopGroup,
            configure: (ChannelPipeline) -> Unit,
        ): Channel = ServerBootstrap()
            .group(acceptors, workers)
            .channel(NioServerSocketChannel::class.java)
            .childHandler(object : ChannelInitializer<SocketChannel>() {
                override fun initChannel(channel: SocketChannel) {
                    configure(channel.pipeline())
                }
            })
            .bind(port)
            .sync()
            .channel()

        private fun shutdown(acceptors: MultiThreadIoEventLoopGroup, workers: MultiThreadIoEventLoopGroup) {
            // Stop accepting before shutting down the loops that handle accepted connections.
            acceptors.shutdownGracefully(0, 5, TimeUnit.SECONDS).awaitUninterruptibly()
            workers.shutdownGracefully(0, 5, TimeUnit.SECONDS).awaitUninterruptibly()
        }
    }
}
