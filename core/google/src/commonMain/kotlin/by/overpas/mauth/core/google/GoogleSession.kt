package by.overpas.mauth.core.google

interface GoogleSession {

    suspend fun accessToken(): Result<AccessToken>

    suspend fun end(account: GoogleAccount)
}
