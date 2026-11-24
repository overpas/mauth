package by.overpas.mauth.core.storage.di

import android.content.Context
import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.storage.DataStoreSecureStorage
import by.overpas.mauth.core.storage.SecureStorageFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import kotlinx.coroutines.CoroutineDispatcher

@BindingContainer
@ContributesTo(AppScope::class)
object AndroidStorageProviders {

    @Provides
    internal fun factory(
        context: Context,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): SecureStorageFactory =
        SecureStorageFactory { serviceName ->
            DataStoreSecureStorage(
                context = context,
                serviceName = serviceName,
                ioDispatcher = ioDispatcher,
            )
        }
}
