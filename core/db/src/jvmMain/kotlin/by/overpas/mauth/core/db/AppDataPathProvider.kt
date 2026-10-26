package by.overpas.mauth.core.db

import dev.zacsweers.metro.Inject
import java.util.Properties

private const val DATA_DIR_PROPERTY = "mauth.data.dir"

@Inject
internal class AppDataPathProvider(private val properties: Properties) : () -> String {

    override fun invoke(): String {
        val osName = properties.getProperty("os.name").lowercase()
        val home = properties.getProperty("user.home")
        val dataDir = properties.getProperty(DATA_DIR_PROPERTY)
        return when {
            dataDir != null -> {
                dataDir
            }

            osName.startsWith("win") -> {
                """$home\AppData\Local\mAuth"""
            }

            osName.startsWith("mac") -> {
                val userName = properties.getProperty("user.name")
                "/Users/$userName/Library/Application Support/mAuth"
            }

            else -> {
                "$home/.m_auth"
            }
        }
    }
}
