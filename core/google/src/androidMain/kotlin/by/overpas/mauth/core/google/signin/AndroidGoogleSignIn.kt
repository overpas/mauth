package by.overpas.mauth.core.google.signin

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.account.GoogleUserInfoApi
import by.overpas.mauth.core.google.error.GoogleException
import dev.zacsweers.metro.Inject

@Inject
internal class AndroidGoogleSignIn(
    private val googleUserInfoApi: GoogleUserInfoApi,
    private val googleSession: GoogleSession,
) : GoogleSignIn {

    override suspend fun begin(loginHint: GoogleAccount?): Result<SignInStep> =
        Result.success(SignInStep.ConsentNeeded)

    override suspend fun complete(accessToken: AccessToken): Result<GoogleAccount> =
        googleUserInfoApi.accountOf(accessToken).onFailure { failure ->
            if (failure is GoogleException.NoAccess) {
                googleSession.invalidate(accessToken)
            }
        }
}
