package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.signin.GoogleSession
import by.overpas.mauth.core.google.signin.oauth.response.TokenResponse

internal interface OAuthSession : GoogleSession {

    suspend fun start(token: TokenResponse)
}
