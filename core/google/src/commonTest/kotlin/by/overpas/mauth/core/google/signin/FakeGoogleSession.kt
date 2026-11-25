package by.overpas.mauth.core.google.signin

import by.overpas.mauth.core.google.account.AccessToken

internal class FakeGoogleSession(private val token: Result<AccessToken>) : GoogleSession {

    override suspend fun accessToken(): Result<AccessToken> =
        token

    override suspend fun end() =
        Unit
}
