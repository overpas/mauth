package by.overpas.mauth.core.google

import android.content.Context
import by.overpas.mauth.core.google.oauth.GoogleOAuthUrls
import by.overpas.mauth.core.google.oauth.GoogleTokenApi
import by.overpas.mauth.core.google.oauth.OAuthClient
import by.overpas.mauth.core.network.NetworkClient
import by.overpas.mauth.core.serialization.JsonCodec
import dev.zacsweers.metro.Inject

@Inject
internal class AndroidGoogleSignInFactory(
    private val context: Context,
    private val accountStore: GoogleAccountStore,
    private val network: NetworkClient,
    private val codec: JsonCodec,
    private val urls: GoogleOAuthUrls,
) {

    fun create(): GoogleSignIn =
        AndroidGoogleSignIn(
            context = context,
            accountStore = accountStore,
            tokenApi = GoogleTokenApi(
                network = network,
                codec = codec,
                client = OAuthClient(id = "", secret = null),
                urls = urls,
            ),
        )
}
