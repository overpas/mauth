package by.overpas.mauth.core.storage

interface SecureStorage {

    suspend fun read(key: String): Result<String?>

    suspend fun write(
        key: String,
        value: String,
    ): Result<Unit>

    suspend fun remove(key: String): Result<Unit>
}
