package by.overpas.mauth.core.google.signin

import by.overpas.mauth.core.google.account.AccessToken

interface GoogleSession {

    suspend fun accessToken(): Result<AccessToken>

    suspend fun invalidate(accessToken: AccessToken)

    suspend fun end()
}
