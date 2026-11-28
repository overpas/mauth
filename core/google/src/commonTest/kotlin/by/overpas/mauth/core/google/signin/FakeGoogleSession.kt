package by.overpas.mauth.core.google.signin

import by.overpas.mauth.core.google.account.AccessToken

internal class FakeGoogleSession(private val tokens: List<Result<AccessToken>>) :
    GoogleSession {

    val invalidated = mutableListOf<AccessToken>()

    override suspend fun accessToken(): Result<AccessToken> =
        tokens.getOrElse(invalidated.size) { tokens.last() }

    override suspend fun invalidate(accessToken: AccessToken) {
        invalidated += accessToken
    }

    override suspend fun end() =
        Unit
}
