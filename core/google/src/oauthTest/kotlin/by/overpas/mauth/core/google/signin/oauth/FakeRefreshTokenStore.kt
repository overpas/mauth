package by.overpas.mauth.core.google.signin.oauth

internal class FakeRefreshTokenStore(
    var token: String? = null,
    private val readFailure: Throwable? = null,
) : RefreshTokenStore {

    override suspend fun read(): Result<String?> =
        readFailure?.let { failure -> Result.failure(failure) } ?: Result.success(token)

    override suspend fun write(token: String): Result<Unit> {
        this.token = token
        return Result.success(Unit)
    }

    override suspend fun clear(): Result<Unit> {
        token = null
        return Result.success(Unit)
    }
}
