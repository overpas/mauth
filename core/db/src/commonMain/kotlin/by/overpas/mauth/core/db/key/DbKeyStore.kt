package by.overpas.mauth.core.db.key

import by.overpas.mauth.core.storage.SecureStorage
import dev.whyoleg.cryptography.random.CryptographyRandom

private const val DB_KEY = "db_key"
private const val DB_KEY_SIZE_BYTES = 32

internal class DbKeyStore(private val secureStorage: SecureStorage) {

    suspend fun loadOrCreate(deleteDatabase: () -> Unit): String =
        secureStorage.read(DB_KEY).getOrThrow() ?: create(deleteDatabase)

    private suspend fun create(deleteDatabase: () -> Unit): String {
        deleteDatabase()
        return CryptographyRandom.nextBytes(DB_KEY_SIZE_BYTES)
            .toSqlCipherRawKey()
            .value
            .also { key -> secureStorage.write(key = DB_KEY, value = key).getOrThrow() }
    }
}
