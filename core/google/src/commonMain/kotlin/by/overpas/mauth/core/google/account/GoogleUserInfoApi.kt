package by.overpas.mauth.core.google.account

internal interface GoogleUserInfoApi {

    suspend fun accountOf(accessToken: AccessToken): Result<GoogleAccount>
}
