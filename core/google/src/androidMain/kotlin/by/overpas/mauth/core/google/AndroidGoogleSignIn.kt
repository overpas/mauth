package by.overpas.mauth.core.google

import dev.zacsweers.metro.Inject

@Inject
internal class AndroidGoogleSignIn(private val googleUserInfoApi: GoogleUserInfoApi) :
    GoogleSignIn {

    override suspend fun begin(loginHint: GoogleAccount?): Result<SignInStep> =
        Result.success(SignInStep.ConsentNeeded)

    override suspend fun complete(accessToken: AccessToken): Result<GoogleAccount> =
        googleUserInfoApi.accountOf(accessToken)
}
