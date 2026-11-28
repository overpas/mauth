package by.overpas.mauth.core.google.signin

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount

interface GoogleSignIn {

    suspend fun begin(loginHint: GoogleAccount?): Result<SignInStep>

    suspend fun complete(accessToken: AccessToken): Result<GoogleAccount>
}
