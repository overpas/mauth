package by.overpas.mauth.core.sync

import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.core.google.GoogleSignIn

internal class FakeGoogleSignIn : GoogleSignIn {

    var clearCount = 0
        private set

    override val isLauncherRequired: Boolean = false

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
