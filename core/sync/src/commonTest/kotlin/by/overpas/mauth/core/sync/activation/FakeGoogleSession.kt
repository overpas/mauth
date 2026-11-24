package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.google.AccessToken
import by.overpas.mauth.core.google.GoogleAccount
import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.core.google.GoogleSession

internal class FakeGoogleSession : GoogleSession {

    val ended = mutableListOf<GoogleAccount>()

    override suspend fun accessToken(): Result<AccessToken> =
        Result.failure(GoogleException.NoAccess())

    override suspend fun end(account: GoogleAccount) {
        ended += account
    }
}
