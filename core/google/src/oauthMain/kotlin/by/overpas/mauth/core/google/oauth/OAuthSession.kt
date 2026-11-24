package by.overpas.mauth.core.google.oauth

import by.overpas.mauth.core.google.GoogleSession
import by.overpas.mauth.core.google.oauth.response.TokenResponse

internal interface OAuthSession : GoogleSession {

    suspend fun start(token: TokenResponse)
}
