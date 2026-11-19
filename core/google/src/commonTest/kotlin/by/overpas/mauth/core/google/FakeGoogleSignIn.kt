package by.overpas.mauth.core.google

internal class FakeGoogleSignIn(private val token: Result<String>) : GoogleSignIn {

    override val isLauncherRequired: Boolean = false

    override suspend fun begin(loginHint: String?): Result<String> =
        Result.failure(GoogleException.NoAccess())

    override suspend fun finish(accessToken: String): Result<String> =
        Result.failure(GoogleException.NoAccess())

    override suspend fun accessToken(): Result<String> =
        token

    override suspend fun clear() =
        Unit
}
