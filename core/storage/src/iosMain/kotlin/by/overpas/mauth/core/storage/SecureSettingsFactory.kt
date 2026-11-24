package by.overpas.mauth.core.storage

import com.russhwolf.settings.Settings

fun interface SecureSettingsFactory {

    fun create(serviceName: String): Settings
}
