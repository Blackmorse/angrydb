package angrydb.server

import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled
import io.netty.channel.embedded.EmbeddedChannel
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NativePingTest {
    private val channel = EmbeddedChannel().also { configureNativePing(it.pipeline(), httpPort = 9001) }

    @AfterTest
    fun releaseBuffers() {
        channel.finishAndReleaseAll()
    }

    @Test
    fun `answers a four byte ping`() {
        send("ping")

        assertReply()
    }

    @Test
    fun `waits for a complete command across reads`() {
        send("pi")
        assertTrue(channel.isOpen)
        assertNull(channel.readOutbound<ByteBuf>())

        send("ng")

        assertReply()
    }

    @Test
    fun `closes without replying to an unknown command`() {
        send("pong")

        assertFalse(channel.isOpen)
        assertNull(channel.readOutbound<ByteBuf>())
    }

    @Test
    fun `HTTP request gets an error with the configured HTTP port`() {
        send("GE")
        send("T /ping HTTP/1.1\r\nHost: localhost\r\n")
        assertTrue(channel.isOpen)
        assertNull(channel.readOutbound<ByteBuf>())

        send("\r\n")

        val response = readResponse()
        assertEquals("HTTP/1.1 400 Bad Request", response.substringBefore("\r\n"))
        assertEquals("Please use port 9001 for the HTTP interface.\n", response.substringAfter("\r\n\r\n"))
        assertFalse(channel.isOpen)
    }

    private fun send(bytes: String) {
        channel.writeInbound(Unpooled.copiedBuffer(bytes, Charsets.US_ASCII))
    }

    private fun assertReply() {
        assertEquals("Ok", readResponse())
        assertFalse(channel.isOpen)
    }

    private fun readResponse(): String = buildString {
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
