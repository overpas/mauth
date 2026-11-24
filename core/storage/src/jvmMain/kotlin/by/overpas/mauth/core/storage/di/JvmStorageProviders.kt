package by.overpas.mauth.core.storage.di

import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.storage.KeyringSecureStorage
import by.overpas.mauth.core.storage.SecureStorageFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import kotlinx.coroutines.CoroutineDispatcher

@BindingContainer
@ContributesTo(AppScope::class)
object JvmStorageProviders {

    @Provides
    internal fun factory(@IoDispatcher ioDispatcher: CoroutineDispatcher): SecureStorageFactory =
        SecureStorageFactory { serviceName ->
            KeyringSecureStorage(
                serviceName = serviceName,
                ioDispatcher = ioDispatcher,
            )
        }
}
