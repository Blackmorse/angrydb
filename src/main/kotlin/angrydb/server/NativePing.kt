package angrydb.server

import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled
import io.netty.channel.ChannelFutureListener
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.ChannelPipeline
import io.netty.channel.SimpleChannelInboundHandler
import io.netty.handler.codec.ByteToMessageDecoder
import io.netty.handler.codec.http.DefaultFullHttpResponse
import io.netty.handler.codec.http.HttpHeaderNames
import io.netty.handler.codec.http.HttpRequest
import io.netty.handler.codec.http.HttpResponseStatus
import io.netty.handler.codec.http.HttpServerCodec
import io.netty.handler.codec.http.HttpUtil

private const val PING = "ping"

internal fun configureNativePing(pipeline: ChannelPipeline, httpPort: Int) {
    pipeline.addLast(NativePingDecoder(httpPort))
}

private class NativePingDecoder(private val httpPort: Int) : ByteToMessageDecoder() {
    override fun decode(ctx: ChannelHandlerContext, input: ByteBuf, out: MutableList<Any>) {
        if (input.readableBytes() < PING.length) return

        when (input.toString(input.readerIndex(), PING.length, Charsets.US_ASCII)) {
            PING -> {
                input.skipBytes(input.readableBytes())
                val response = ctx.alloc().buffer(2).writeByte('O'.code).writeByte('k'.code)
                ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE)
            }
            "GET ", "POST", "HEAD", "PUT ", "PATC", "DELE", "OPTI", "TRAC", "CONN" -> {
                // Removing the decoder forwards the original bytes to Netty for HTTP parsing.
                ctx.pipeline().addLast(HttpServerCodec(), WrongHttpPortHandler(httpPort))
                ctx.pipeline().remove(this)
            }
            else -> {
                input.skipBytes(input.readableBytes())
                ctx.close()
            }
        }
    }
}

private class WrongHttpPortHandler(private val httpPort: Int) : SimpleChannelInboundHandler<HttpRequest>() {
    override fun channelRead0(ctx: ChannelHandlerContext, request: HttpRequest) {
        if (!request.decoderResult().isSuccess) {
            ctx.close()
            return
        }

        val body = Unpooled.copiedBuffer("Please use port $httpPort for the HTTP interface.\n", Charsets.UTF_8)
        val response = DefaultFullHttpResponse(request.protocolVersion(), HttpResponseStatus.BAD_REQUEST, body)
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/plain; charset=utf-8")
        HttpUtil.setContentLength(response, body.readableBytes().toLong())
        HttpUtil.setKeepAlive(response, false)
        ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE)
    }
}
