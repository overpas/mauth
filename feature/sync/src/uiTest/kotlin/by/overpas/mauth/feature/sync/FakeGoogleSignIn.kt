package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.signin.GoogleSignIn
import by.overpas.mauth.core.google.signin.SignInStep

class FakeGoogleSignIn(
    private val step: Result<SignInStep> =
        Result.success(SignInStep.SignedIn(GoogleAccount("me@example.com"))),
) : GoogleSignIn {

    val hints = mutableListOf<GoogleAccount?>()

    val completed = mutableListOf<AccessToken>()

    override suspend fun begin(loginHint: GoogleAccount?): Result<SignInStep> {
        hints.add(loginHint)
        return step
    }

    override suspend fun complete(accessToken: AccessToken): Result<GoogleAccount> {
        completed.add(accessToken)
        return Result.success(GoogleAccount("me@example.com"))
    }
}
