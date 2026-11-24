package by.overpas.mauth.core.db.di

import by.overpas.mauth.core.db.key.DbKeySettingsFactory
import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.coroutines.SuspendSettings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.GraphPrivate
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
@ContributesTo(AppScope::class)
object AndroidDbKeyStoreProviders {

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    @OptIn(ExperimentalSettingsApi::class)
    internal fun settings(factory: DbKeySettingsFactory): SuspendSettings =
        factory.create()
}
