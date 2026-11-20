package by.overpas.mauth.core.google

import by.overpas.mauth.core.google.oauth.GoogleOAuthSignIn
import by.overpas.mauth.core.google.oauth.GoogleOAuthUrls
import by.overpas.mauth.core.google.oauth.GoogleTokenApi
import by.overpas.mauth.core.google.oauth.OAuthClient
import by.overpas.mauth.core.network.NetworkClient
import by.overpas.mauth.core.serialization.JsonCodec
import dev.zacsweers.metro.Inject
import kotlin.time.Instant

@Inject
internal class JvmGoogleSignInFactory(
    private val network: NetworkClient,
    private val codec: JsonCodec,
    private val browser: JvmBrowserAuthorizer,
    private val tokens: JvmRefreshTokenStore,
    private val currentTime: () -> Instant,
    private val urls: GoogleOAuthUrls,
) {

    fun create(): GoogleSignIn {
        val client = OAuthClient(
            id = GoogleClientConfig.DESKTOP_CLIENT_ID,
            secret = GoogleClientConfig.DESKTOP_CLIENT_SECRET.ifEmpty { null },
        )
        return GoogleOAuthSignIn(
            tokenApi = GoogleTokenApi(
                network = network,
                codec = codec,
                client = client,
                urls = urls,
            ),
            browser = browser,
            tokens = tokens,
            clientId = client.id,
            authorizeUrl = urls.authorize,
            currentTime = currentTime,
        )
    }
}
