package by.overpas.mauth.core.google

internal class FakeGoogleSession(private val token: Result<AccessToken>) : GoogleSession {

    override suspend fun accessToken(): Result<AccessToken> =
        token

    override suspend fun end(account: GoogleAccount) =
        Unit
}
