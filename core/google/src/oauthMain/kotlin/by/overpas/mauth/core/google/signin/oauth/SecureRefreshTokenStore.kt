package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.storage.SecureStorageFactory
import dev.zacsweers.metro.Inject

private const val SERVICE_NAME = "by.overpas.mauth.google"
private const val REFRESH_TOKEN_KEY = "refresh_token"

@Inject
internal class SecureRefreshTokenStore(secureStorageFactory: SecureStorageFactory) :
    RefreshTokenStore {

    private val secureStorage = secureStorageFactory.create(SERVICE_NAME)

    override suspend fun read(): Result<String?> =
        secureStorage.read(REFRESH_TOKEN_KEY)

    override suspend fun write(token: String): Result<Unit> =
        secureStorage.write(key = REFRESH_TOKEN_KEY, value = token)

    override suspend fun clear(): Result<Unit> =
        secureStorage.remove(REFRESH_TOKEN_KEY)
}
