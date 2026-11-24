package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.google.signin.GoogleSession

internal class FakeGoogleSession : GoogleSession {

    val ended = mutableListOf<GoogleAccount>()

    override suspend fun accessToken(): Result<AccessToken> =
        Result.failure(GoogleException.NoAccess())

    override suspend fun end(account: GoogleAccount) {
        ended += account
    }
}
