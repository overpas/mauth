package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.core.google.GoogleSignIn

internal class FakeGoogleSignIn : GoogleSignIn {

    var clearCount = 0
        private set

    override val isUiRequired: Boolean = false

    override suspend fun begin(loginHint: String?): Result<String> =
        Result.failure(GoogleException.NoAccess())

    override suspend fun finish(accessToken: String): Result<String> =
        Result.failure(GoogleException.NoAccess())

    override suspend fun accessToken(): Result<String> =
        Result.failure(GoogleException.NoAccess())

    override suspend fun clear() {
        clearCount++
    }
}
