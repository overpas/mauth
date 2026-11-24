package by.overpas.mauth.core.storage.di

import by.overpas.mauth.core.storage.KeychainSettingsFactory
import by.overpas.mauth.core.storage.SecureSettingsFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object IosStorageProviders {

    @Provides
    internal fun secureSettingsFactory(
        keychainSettingsFactory: KeychainSettingsFactory,
    ): SecureSettingsFactory =
        keychainSettingsFactory
}
