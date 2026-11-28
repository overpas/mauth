package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.arch.di.IoDispatcher
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.awt.Desktop

@Inject
internal class JvmBrowserAuthorizer(
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val loopbackServer: LoopbackServer,
) : BrowserAuthorizer {

    override suspend fun authorize(
        urlFor: (redirectUri: String) -> String,
    ): Result<BrowserResponse> =
        withContext(ioDispatcher) {
            loopbackServer.awaitCallback(
                urlFor = urlFor,
                openBrowser = { uri -> Desktop.getDesktop().browse(uri) },
            )
        }
}
