package by.overpas.mauth.core.google

interface GoogleUserInfoApi {

    suspend fun emailOf(accessToken: String): Result<String>
}
