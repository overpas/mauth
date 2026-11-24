package by.overpas.mauth.core.storage

import com.github.javakeyring.BackendNotSupportedException
import com.github.javakeyring.Keyring
import com.github.javakeyring.PasswordAccessException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

internal class KeyringSecureStorage(
    private val serviceName: String,
    private val ioDispatcher: CoroutineDispatcher,
) : SecureStorage {

    private val keyring: Result<Keyring> by lazy {
        try {
            Result.success(Keyring.create())
        } catch (e: BackendNotSupportedException) {
            Result.failure(e)
        }
    }

    override suspend fun read(key: String): Result<String?> =
        withContext(ioDispatcher) {
            keyring.mapCatching { it.getPassword(serviceName, key) }
                .recoverCatching { failure ->
                    if (failure is PasswordAccessException) null else throw failure
                }
        }

    override suspend fun write(
        key: String,
        value: String,
    ): Result<Unit> =
        withContext(ioDispatcher) {
            keyring.mapCatching { it.setPassword(serviceName, key, value) }
        }

    override suspend fun remove(key: String): Result<Unit> =
        withContext(ioDispatcher) {
            keyring.mapCatching { it.deletePassword(serviceName, key) }
                .recoverCatching { failure ->
                    if (failure is PasswordAccessException) Unit else throw failure
                }
        }
}
