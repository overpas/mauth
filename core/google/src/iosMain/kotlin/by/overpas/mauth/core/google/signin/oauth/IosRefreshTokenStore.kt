package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.storage.SecureSettingsFactory
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

private const val SERVICE_NAME = "by.overpas.mauth.google"
private const val REFRESH_TOKEN_KEY = "google_refresh_token"

@Inject
internal class IosRefreshTokenStore(
    private val secureSettingsFactory: SecureSettingsFactory,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : RefreshTokenStore {

    private val settings by lazy { secureSettingsFactory.create(SERVICE_NAME) }

    override suspend fun read(): Result<String?> =
        withContext(ioDispatcher) { Result.success(settings.getStringOrNull(REFRESH_TOKEN_KEY)) }

    override suspend fun write(token: String): Result<Unit> =
        withContext(ioDispatcher) {
            settings.putString(REFRESH_TOKEN_KEY, token)
            Result.success(Unit)
        }

    override suspend fun clear(): Result<Unit> =
        withContext(ioDispatcher) {
            settings.remove(REFRESH_TOKEN_KEY)
            Result.success(Unit)
        }
}
