package by.overpas.mauth.core.storage.di

import android.content.Context
import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.storage.CachingSecureStorageFactory
import by.overpas.mauth.core.storage.DataStoreSecureStorage
import by.overpas.mauth.core.storage.SecureStorageFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher

@BindingContainer
@ContributesTo(AppScope::class)
object AndroidStorageProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun factory(
        context: Context,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): SecureStorageFactory =
        CachingSecureStorageFactory { serviceName ->
            DataStoreSecureStorage(
                context = context,
                serviceName = serviceName,
                ioDispatcher = ioDispatcher,
            )
        }
}
