package by.overpas.mauth.core.google.signin

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount

interface GoogleSession {

    suspend fun accessToken(): Result<AccessToken>

    suspend fun end(account: GoogleAccount)
}
