package by.overpas.mauth.core.google

internal interface GoogleUserInfoApi {

    suspend fun accountOf(accessToken: AccessToken): Result<GoogleAccount>
}
