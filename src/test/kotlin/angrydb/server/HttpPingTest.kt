package angrydb.server

import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled
import io.netty.channel.embedded.EmbeddedChannel
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HttpPingTest {
    private val channel = EmbeddedChannel().also { configureHttpPing(it.pipeline()) }

    @AfterTest
    fun releaseBuffers() {
        channel.finishAndReleaseAll()
    }

    @Test
    fun `GET ping returns Ok`() {
        val response = request("GET", "/ping")

        assertEquals("HTTP/1.1 200 OK", response.substringBefore("\r\n"))
        assertEquals("Ok", response.substringAfter("\r\n\r\n"))
    }

    @Test
    fun `other paths return 404`() {
        val response = request("GET", "/query")

        assertEquals("HTTP/1.1 404 Not Found", response.substringBefore("\r\n"))
    }

    @Test
    fun `other methods on ping return 405`() {
        val response = request("POST", "/ping")

        assertEquals("HTTP/1.1 405 Method Not Allowed", response.substringBefore("\r\n"))
        assertTrue(response.contains("\r\nallow: GET\r\n", ignoreCase = true))
    }

    private fun request(method: String, path: String): String {
        val request = "$method $path HTTP/1.1\r\nHost: localhost\r\n\r\n"
        channel.writeInbound(Unpooled.copiedBuffer(request, Charsets.US_ASCII))
        return buildString {
            while (true) {
                val buffer = channel.readOutbound<ByteBuf>() ?: break
                try {
                    append(buffer.toString(Charsets.US_ASCII))
                } finally {
                    buffer.release()
                }
            }
        }
    }
}
