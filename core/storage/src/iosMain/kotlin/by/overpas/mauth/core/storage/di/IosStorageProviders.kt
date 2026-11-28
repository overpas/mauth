package by.overpas.mauth.core.storage.di

import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.storage.CachingSecureStorageFactory
import by.overpas.mauth.core.storage.KeychainSecureStorage
import by.overpas.mauth.core.storage.SecureStorageFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher

@BindingContainer
@ContributesTo(AppScope::class)
object IosStorageProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun factory(@IoDispatcher ioDispatcher: CoroutineDispatcher): SecureStorageFactory =
        CachingSecureStorageFactory { serviceName ->
            KeychainSecureStorage(
                serviceName = serviceName,
                ioDispatcher = ioDispatcher,
            )
        }
}
