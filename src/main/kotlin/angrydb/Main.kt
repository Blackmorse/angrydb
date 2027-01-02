package angrydb

import angrydb.config.loadConfig
import angrydb.server.AngryDbServer
import kotlin.io.path.Path

fun main(args: Array<String>) {
    require(args.size <= 1) { "Usage: angrydb [config.properties]" }
    val config = loadConfig(args.firstOrNull()?.let { Path(it) })

    AngryDbServer.start(config.server).use { server ->
        Runtime.getRuntime().addShutdownHook(Thread(server::close, "angrydb-shutdown"))
        server.awaitClose()
    }
}
