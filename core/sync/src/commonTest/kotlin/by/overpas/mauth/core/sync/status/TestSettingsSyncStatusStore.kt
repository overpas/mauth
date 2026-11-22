package by.overpas.mauth.core.sync.status

import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.Settings
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope

internal fun TestScope.settingsSyncStatusStore(
    settings: Settings = MapSettings(),
): SettingsSyncStatusStore =
    SettingsSyncStatusStore(
        settings = lazyOf(settings),
        ioDispatcher = StandardTestDispatcher(testScheduler),
    )
