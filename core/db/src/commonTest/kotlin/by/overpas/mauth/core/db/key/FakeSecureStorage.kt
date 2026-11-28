package by.overpas.mauth.core.db.key

import by.overpas.mauth.core.storage.SecureStorage

internal class FakeSecureStorage(
    private val values: MutableMap<String, String> = mutableMapOf(),
    private val readFailure: Throwable? = null,
) : SecureStorage {

    override suspend fun read(key: String): Result<String?> =
        readFailure?.let { failure -> Result.failure(failure) } ?: Result.success(values[key])

    override suspend fun write(
        key: String,
        value: String,
    ): Result<Unit> {
        values[key] = value
        return Result.success(Unit)
    }

    override suspend fun remove(key: String): Result<Unit> {
        values.remove(key)
        return Result.success(Unit)
    }
}
