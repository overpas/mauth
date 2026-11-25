package by.overpas.mauth.core.platform

import com.russhwolf.settings.PropertiesSettings
import com.russhwolf.settings.Settings
import dev.zacsweers.metro.Inject
import java.io.File
import java.util.Properties

private const val SETTINGS_FILE_NAME = "settings.properties"

@Inject
internal class JvmSettingsFactory(private val appDataPathProvider: AppDataPathProvider) {

    fun create(): Settings {
        val directory = File(appDataPathProvider())
        directory.mkdirs()
        val file = directory.resolve(SETTINGS_FILE_NAME)
        val properties = Properties()
        if (file.exists()) {
            file.inputStream().use(properties::load)
        }
        return PropertiesSettings(properties) { modified ->
            synchronized(modified) {
                file.outputStream().use { modified.store(it, null) }
            }
        }
    }
}
