package by.overpas.mauth.core.google.signin.oauth

internal class FakeRefreshTokenStore(private var token: String? = null) : RefreshTokenStore {

    override suspend fun read(): Result<String?> =
        Result.success(token)

    override suspend fun write(token: String): Result<Unit> {
        this.token = token
        return Result.success(Unit)
    }

    override suspend fun clear(): Result<Unit> {
        token = null
        return Result.success(Unit)
    }
}
