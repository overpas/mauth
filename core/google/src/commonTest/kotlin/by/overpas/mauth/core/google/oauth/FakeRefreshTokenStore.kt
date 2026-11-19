package by.overpas.mauth.core.google.oauth

internal class FakeRefreshTokenStore(private var token: String? = null) : RefreshTokenStore {

    override fun read(): Result<String?> =
        Result.success(token)

    override fun write(token: String): Result<Unit> {
        this.token = token
        return Result.success(Unit)
    }

    override fun clear(): Result<Unit> {
        token = null
        return Result.success(Unit)
    }
}
