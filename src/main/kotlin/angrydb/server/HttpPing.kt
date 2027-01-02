package angrydb.server

import io.netty.buffer.Unpooled
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.ChannelPipeline
import io.netty.channel.SimpleChannelInboundHandler
import io.netty.handler.codec.http.DefaultFullHttpResponse
import io.netty.handler.codec.http.FullHttpRequest
import io.netty.handler.codec.http.HttpHeaderNames
import io.netty.handler.codec.http.HttpMethod
import io.netty.handler.codec.http.HttpObjectAggregator
import io.netty.handler.codec.http.HttpResponseStatus
import io.netty.handler.codec.http.HttpServerCodec
import io.netty.handler.codec.http.HttpServerKeepAliveHandler
import io.netty.handler.codec.http.HttpUtil
import io.netty.handler.codec.http.QueryStringDecoder

internal fun configureHttpPing(pipeline: ChannelPipeline) {
    pipeline.addLast(HttpServerCodec(), HttpServerKeepAliveHandler(), HttpObjectAggregator(8192), HttpPingHandler())
}

private class HttpPingHandler : SimpleChannelInboundHandler<FullHttpRequest>() {
    override fun channelRead0(ctx: ChannelHandlerContext, request: FullHttpRequest) {
        val status = when {
            !request.decoderResult().isSuccess -> HttpResponseStatus.BAD_REQUEST
            QueryStringDecoder(request.uri()).rawPath() != "/ping" -> HttpResponseStatus.NOT_FOUND
            request.method() != HttpMethod.GET -> HttpResponseStatus.METHOD_NOT_ALLOWED
            else -> HttpResponseStatus.OK
        }
        val body = if (status == HttpResponseStatus.OK) {
            Unpooled.copiedBuffer("Ok", Charsets.US_ASCII)
        } else {
            Unpooled.EMPTY_BUFFER
        }
        val response = DefaultFullHttpResponse(request.protocolVersion(), status, body)
        HttpUtil.setContentLength(response, body.readableBytes().toLong())
        when (status) {
            HttpResponseStatus.OK -> response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/plain; charset=utf-8")
            HttpResponseStatus.METHOD_NOT_ALLOWED -> response.headers().set(HttpHeaderNames.ALLOW, HttpMethod.GET.name())
        }
        ctx.writeAndFlush(response)
    }
}
