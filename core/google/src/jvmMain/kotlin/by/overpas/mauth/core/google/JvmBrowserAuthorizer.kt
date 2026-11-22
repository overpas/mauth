package by.overpas.mauth.core.google

import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.google.oauth.BrowserAuthorizer
import by.overpas.mauth.core.google.oauth.response.BrowserResponse
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Inject
internal class JvmBrowserAuthorizer(
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val loopbackServer: LoopbackServer,
) : BrowserAuthorizer {

    override suspend fun authorize(
        urlFor: (redirectUri: String) -> String,
    ): Result<BrowserResponse> =
        withContext(ioDispatcher) { loopbackServer.awaitCallback(urlFor) }
}
