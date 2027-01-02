package angrydb.config

import com.sksamuel.hoplite.ConfigLoaderBuilder
import com.sksamuel.hoplite.ExperimentalHoplite
import com.sksamuel.hoplite.addPathSource
import com.sksamuel.hoplite.addResourceSource
import java.nio.file.Path

internal data class AngryDbConfig(val server: ServerConfig)

internal data class ServerConfig(val port: Int, val httpPort: Int)

@OptIn(ExperimentalHoplite::class)
internal fun loadConfig(file: Path? = null): AngryDbConfig {
    val builder = ConfigLoaderBuilder.defaultWithoutPropertySources()
    if (file != null) {
        builder.addPathSource(file, allowEmpty = true)
    }
    return builder
        .withExplicitSealedTypes()
        .addResourceSource("/angrydb-defaults.properties")
        .build()
        .loadConfigOrThrow<AngryDbConfig>()
}
