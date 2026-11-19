package by.overpas.mauth.core.google.oauth

internal interface BrowserAuthorizer {

    suspend fun authorize(urlFor: (redirectUri: String) -> String): Result<BrowserResponse>
}
