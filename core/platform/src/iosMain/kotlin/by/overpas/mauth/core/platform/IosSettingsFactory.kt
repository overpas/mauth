package by.overpas.mauth.core.platform

import com.russhwolf.settings.NSUserDefaultsSettings
import com.russhwolf.settings.Settings
import dev.zacsweers.metro.Inject
import platform.Foundation.NSUserDefaults

@Inject
internal class IosSettingsFactory {

    fun create(): Settings =
        NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults)
}
