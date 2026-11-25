package by.overpas.mauth.core.google.signin

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.account.GoogleUserInfoApi
import dev.zacsweers.metro.Inject

@Inject
internal class AndroidGoogleSignIn(private val googleUserInfoApi: GoogleUserInfoApi) :
    GoogleSignIn {

    override suspend fun begin(loginHint: GoogleAccount?): Result<SignInStep> =
        Result.success(SignInStep.ConsentNeeded)

    override suspend fun complete(accessToken: AccessToken): Result<GoogleAccount> =
        googleUserInfoApi.accountOf(accessToken)
}
