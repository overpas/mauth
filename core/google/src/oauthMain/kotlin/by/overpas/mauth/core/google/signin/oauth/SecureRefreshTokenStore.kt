package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.storage.SecureStorageFactory

private const val SERVICE_NAME = "by.overpas.mauth.google"

internal class SecureRefreshTokenStore(
    secureStorageFactory: SecureStorageFactory,
    private val key: String,
) : RefreshTokenStore {

    private val secureStorage = secureStorageFactory.create(SERVICE_NAME)

    override suspend fun read(): Result<String?> =
        secureStorage.read(key)

    override suspend fun write(token: String): Result<Unit> =
        secureStorage.write(key = key, value = token)

    override suspend fun clear(): Result<Unit> =
        secureStorage.remove(key)
}
