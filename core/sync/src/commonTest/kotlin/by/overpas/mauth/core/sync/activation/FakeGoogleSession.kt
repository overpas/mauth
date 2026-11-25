package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.google.signin.GoogleSession

internal class FakeGoogleSession(private val onEnd: suspend () -> Unit = {}) : GoogleSession {

    var isEnded = false
        private set

    override suspend fun accessToken(): Result<AccessToken> =
        Result.failure(GoogleException.NoAccess())

    override suspend fun invalidate(accessToken: AccessToken) =
        Unit

    override suspend fun end() {
        onEnd()
        isEnded = true
    }
}
