package by.overpas.mauth.core.storage

internal class StubSecureStorage : SecureStorage {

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
