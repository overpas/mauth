package by.overpas.mauth.core.db.di

import by.overpas.mauth.core.db.key.DbKeyStore
import by.overpas.mauth.core.storage.SecureStorageFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.GraphPrivate
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

private const val SERVICE_NAME = "by.overpas.mauth"

@BindingContainer
@ContributesTo(AppScope::class)
object IosDbKeyStoreProviders {

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun create(secureStorageFactory: SecureStorageFactory): DbKeyStore =
        DbKeyStore(secureStorageFactory.create(SERVICE_NAME))
}
