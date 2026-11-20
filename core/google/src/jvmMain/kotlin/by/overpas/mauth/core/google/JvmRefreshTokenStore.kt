package by.overpas.mauth.core.google

import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.google.oauth.RefreshTokenStore
import com.github.javakeyring.BackendNotSupportedException
import com.github.javakeyring.Keyring
import com.github.javakeyring.PasswordAccessException
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

private const val SERVICE = "by.overpas.mauth.google"
private const val ACCOUNT = "refresh_token"

@Inject
internal class JvmRefreshTokenStore(@IoDispatcher private val ioDispatcher: CoroutineDispatcher) :
    RefreshTokenStore {

    private val keyring: Result<Keyring> by lazy {
        try {
            Result.success(Keyring.create())
        } catch (e: BackendNotSupportedException) {
            Result.failure(e)
        }
    }

    override suspend fun read(): Result<String?> =
        withContext(ioDispatcher) {
            keyring.mapCatching { it.getPassword(SERVICE, ACCOUNT) }
                .recoverCatching { failure ->
                    if (failure is PasswordAccessException) null else throw failure
                }
        }

    override suspend fun write(token: String): Result<Unit> =
        withContext(ioDispatcher) {
            keyring.mapCatching { it.setPassword(SERVICE, ACCOUNT, token) }
        }

    override suspend fun clear(): Result<Unit> =
        withContext(ioDispatcher) {
            keyring.mapCatching { it.deletePassword(SERVICE, ACCOUNT) }
                .recoverCatching { failure ->
                    if (failure is PasswordAccessException) Unit else throw failure
                }
        }
}
