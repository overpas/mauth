package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.GoogleSignIn

class FakeGoogleSignIn(
    private val outcome: Result<String> = Result.success("me@example.com"),
    override val isLauncherRequired: Boolean = false,
) : GoogleSignIn {

    val hints = mutableListOf<String?>()

    val finishedTokens = mutableListOf<String>()

    override suspend fun begin(loginHint: String?): Result<String> {
        hints.add(loginHint)
        return outcome
    }

    override suspend fun finish(accessToken: String): Result<String> {
        finishedTokens.add(accessToken)
        return outcome
    }

    override suspend fun accessToken(): Result<String> =
        outcome

    override suspend fun clear() =
        Unit
}
