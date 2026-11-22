package by.overpas.mauth.core.google

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.google.oauth.BrowserAuthorizer
import by.overpas.mauth.core.google.oauth.OAuthClient
import by.overpas.mauth.core.google.oauth.response.BrowserResponse
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.AuthenticationServices.ASPresentationAnchor
import platform.AuthenticationServices.ASWebAuthenticationPresentationContextProvidingProtocol
import platform.AuthenticationServices.ASWebAuthenticationSession
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIWindow
import platform.darwin.NSObject
import kotlin.coroutines.resume

private const val CLIENT_ID_SUFFIX = ".apps.googleusercontent.com"
private const val SCHEME_PREFIX = "com.googleusercontent.apps."
private const val REDIRECT_PATH = ":/oauth2redirect"

@Inject
internal class IosBrowserAuthorizer(
    private val oAuthClient: OAuthClient,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
) : BrowserAuthorizer {

    private val anchorProvider = AnchorProvider()

    override suspend fun authorize(
        urlFor: (redirectUri: String) -> String,
    ): Result<BrowserResponse> {
        val scheme = SCHEME_PREFIX + oAuthClient.id.removeSuffix(CLIENT_ID_SUFFIX)
        val redirectUri = scheme + REDIRECT_PATH
        val url = NSURL.URLWithString(urlFor(redirectUri))
            ?: return Result.failure(GoogleException.NoAccess())
        return withContext(mainDispatcher) {
            suspendCancellableCoroutine { continuation ->
                val session = ASWebAuthenticationSession(
                    uRL = url,
                    callbackURLScheme = scheme,
                ) { callbackUrl, error ->
                    val callback = callbackUrl?.absoluteString
                    continuation.resume(
                        if (callback != null && error == null) {
                            Result.success(BrowserResponse(redirectUri, callback))
                        } else {
                            Result.failure(GoogleException.NoAccess())
                        },
                    )
                }
                session.apply {
                    presentationContextProvider = anchorProvider
                    start()
                }
                continuation.invokeOnCancellation { session.cancel() }
            }
        }
    }

    private class AnchorProvider :
        NSObject(),
        ASWebAuthenticationPresentationContextProvidingProtocol {

        override fun presentationAnchorForWebAuthenticationSession(
            session: ASWebAuthenticationSession,
        ): ASPresentationAnchor =
            UIApplication.sharedApplication.windows
                .filterIsInstance<UIWindow>()
                .firstOrNull { it.isKeyWindow() }
                ?: UIWindow()
    }
}
