package by.overpas.mauth.core.google

import by.overpas.mauth.core.google.oauth.BrowserAuthorizer
import by.overpas.mauth.core.google.oauth.GoogleOAuthSignIn
import by.overpas.mauth.core.google.oauth.GoogleOAuthUrls
import by.overpas.mauth.core.google.oauth.GoogleTokenApi
import by.overpas.mauth.core.google.oauth.OAuthClient
import by.overpas.mauth.core.google.oauth.RefreshTokenStore
import dev.zacsweers.metro.Inject
import kotlin.time.Instant

@Inject
internal class OAuthGoogleSignInFactory(
    private val tokenApi: GoogleTokenApi,
    private val browser: BrowserAuthorizer,
    private val tokens: RefreshTokenStore,
    private val client: OAuthClient,
    private val currentTime: () -> Instant,
    private val urls: GoogleOAuthUrls,
) {

    fun create(): GoogleSignIn =
        GoogleOAuthSignIn(
            tokenApi = tokenApi,
            browser = browser,
            tokens = tokens,
            clientId = client.id,
            authorizeUrl = urls.authorize,
            currentTime = currentTime,
        )
}
