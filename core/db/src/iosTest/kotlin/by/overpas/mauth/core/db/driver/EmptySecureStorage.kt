package by.overpas.mauth.core.db.driver

import by.overpas.mauth.core.storage.SecureStorage

internal class EmptySecureStorage : SecureStorage {

    override suspend fun read(key: String): Result<String?> =
        Result.success(null)

    override suspend fun write(
        key: String,
        value: String,
    ): Result<Unit> =
        Result.success(Unit)

    override suspend fun remove(key: String): Result<Unit> =
        Result.success(Unit)
}
