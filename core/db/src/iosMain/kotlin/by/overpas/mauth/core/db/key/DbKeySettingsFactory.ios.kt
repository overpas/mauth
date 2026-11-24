package by.overpas.mauth.core.db.key

import by.overpas.mauth.core.storage.SecureSettingsFactory
import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.coroutines.SuspendSettings
import com.russhwolf.settings.coroutines.toSuspendSettings
import dev.zacsweers.metro.Inject

private const val SERVICE_NAME = "by.overpas.mauth"

@Inject
@OptIn(ExperimentalSettingsApi::class)
internal class DbKeySettingsFactory(private val secureSettingsFactory: SecureSettingsFactory) {

    fun create(): SuspendSettings =
        secureSettingsFactory.create(SERVICE_NAME).toSuspendSettings()
}
