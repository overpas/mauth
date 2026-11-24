package by.overpas.mauth.core.storage.di

import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.storage.KeychainSecureStorage
import by.overpas.mauth.core.storage.SecureStorageFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import kotlinx.coroutines.CoroutineDispatcher

@BindingContainer
@ContributesTo(AppScope::class)
object IosStorageProviders {

    @Provides
    internal fun factory(@IoDispatcher ioDispatcher: CoroutineDispatcher): SecureStorageFactory =
        SecureStorageFactory { serviceName ->
            KeychainSecureStorage(
                serviceName = serviceName,
                ioDispatcher = ioDispatcher,
            )
        }
}
