package angrydb.config

import com.sksamuel.hoplite.ConfigException
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ConfigTest {
    @Test
    fun `loads both default ports`() {
        assertEquals(ServerConfig(port = 6767, httpPort = 7676), loadConfig().server)
    }

    @Test
    fun `loads both configured ports`(@TempDir directory: Path) {
        val file = directory.resolve("server.properties")
        file.writeText("server.port=9000\nserver.httpPort=9001")

        assertEquals(ServerConfig(port = 9000, httpPort = 9001), loadConfig(file).server)
    }

    @Test
    fun `keeps the default for an omitted port`(@TempDir directory: Path) {
        val file = directory.resolve("server.properties")
        file.writeText("server.httpPort=9001")

        assertEquals(ServerConfig(port = 6767, httpPort = 9001), loadConfig(file).server)
    }

    @Test
    fun `rejects a nonnumeric port`(@TempDir directory: Path) {
        val file = directory.resolve("server.properties")
        file.writeText("server.port=invalid")

        assertFailsWith<ConfigException> { loadConfig(file) }
    }
}
