package by.overpas.mauth.core.google.oauth

import by.overpas.mauth.core.google.oauth.response.BrowserResponse

internal class FakeBrowserAuthorizer(
    private val redirectUri: String,
    private val outcome: (authorizationUrl: String) -> Result<String>,
) : BrowserAuthorizer {

    val urls = mutableListOf<String>()

    override suspend fun authorize(
        urlFor: (redirectUri: String) -> String,
    ): Result<BrowserResponse> {
        val url = urlFor(redirectUri)
        urls.add(url)
        return outcome(url).map { callbackUrl -> BrowserResponse(redirectUri, callbackUrl) }
    }
}
