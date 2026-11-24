package by.overpas.mauth.core.google.signin

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount

internal class FakeGoogleSession(private val token: Result<AccessToken>) : GoogleSession {

    override suspend fun accessToken(): Result<AccessToken> =
        token

    override suspend fun end(account: GoogleAccount) =
        Unit
}
