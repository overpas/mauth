package by.overpas.mauth.core.db

import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.coroutines.SuspendSettings
import dev.whyoleg.cryptography.random.CryptographyRandom
import dev.zacsweers.metro.Inject

private const val DB_KEY = "db_key"
private const val DB_KEY_SIZE_BYTES = 32

@Inject
@OptIn(ExperimentalSettingsApi::class)
internal class DbKeyStore(private val settings: Lazy<SuspendSettings>) {

    suspend fun load(): String =
        settings.value.getStringOrNull(DB_KEY)
            ?: CryptographyRandom.nextBytes(DB_KEY_SIZE_BYTES)
                .toSqlCipherRawKey()
                .also { key -> settings.value.putString(DB_KEY, key) }
}
