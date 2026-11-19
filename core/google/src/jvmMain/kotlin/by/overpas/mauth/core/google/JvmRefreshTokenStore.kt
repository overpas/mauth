package by.overpas.mauth.core.google

import by.overpas.mauth.core.google.oauth.RefreshTokenStore
import com.github.javakeyring.BackendNotSupportedException
import com.github.javakeyring.Keyring
import com.github.javakeyring.PasswordAccessException
import dev.zacsweers.metro.Inject

private const val SERVICE = "by.overpas.mauth.google"
private const val ACCOUNT = "refresh_token"

@Inject
internal class JvmRefreshTokenStore : RefreshTokenStore {

    private val keyring: Result<Keyring> by lazy {
        try {
            Result.success(Keyring.create())
        } catch (e: BackendNotSupportedException) {
            Result.failure(e)
        }
    }

    override fun read(): Result<String?> =
        keyring.mapCatching { it.getPassword(SERVICE, ACCOUNT) }
            .recoverCatching { failure ->
                if (failure is PasswordAccessException) null else throw failure
            }

    override fun write(token: String): Result<Unit> =
        keyring.mapCatching { it.setPassword(SERVICE, ACCOUNT, token) }

    override fun clear(): Result<Unit> =
        keyring.mapCatching { it.deletePassword(SERVICE, ACCOUNT) }
            .recoverCatching { failure ->
                if (failure is PasswordAccessException) Unit else throw failure
            }
}
