package by.overpas.mauth.core.google

interface GoogleSignIn {

    suspend fun begin(loginHint: GoogleAccount?): Result<SignInStep>

    suspend fun complete(accessToken: AccessToken): Result<GoogleAccount>
}
