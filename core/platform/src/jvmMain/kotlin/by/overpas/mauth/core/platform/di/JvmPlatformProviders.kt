package by.overpas.mauth.core.platform.di

import by.overpas.mauth.core.platform.JvmSettingsFactory
import by.overpas.mauth.core.platform.state.FileStateSaver
import by.overpas.mauth.core.platform.state.StateSaver
import com.russhwolf.settings.Settings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.serialization.json.Json

@BindingContainer
internal abstract class JvmPlatformProviders {

    @Binds
    internal abstract val FileStateSaver.bind: StateSaver

    companion object {

        @Provides
        @SingleIn(AppScope::class)
        fun json(): Json =
            Json

        @Provides
        @SingleIn(AppScope::class)
        fun settings(factory: JvmSettingsFactory): Settings =
            factory.create()
    }
}
