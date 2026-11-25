package by.overpas.mauth.core.google.account

import com.russhwolf.settings.Settings
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope

internal fun TestScope.settingsGoogleAccountStore(settings: Settings): SettingsGoogleAccountStore =
    SettingsGoogleAccountStore(
        settings = lazyOf(settings),
        ioDispatcher = StandardTestDispatcher(testScheduler),
    )
