package by.overpas.mauth.core.google.oauth

import by.overpas.mauth.core.google.oauth.response.BrowserResponse

internal interface BrowserAuthorizer {

    suspend fun authorize(urlFor: (redirectUri: String) -> String): Result<BrowserResponse>
}
