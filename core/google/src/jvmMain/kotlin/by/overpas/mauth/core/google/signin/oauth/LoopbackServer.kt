package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.error.GoogleException
import dev.zacsweers.metro.Inject
import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.SocketTimeoutException
import java.net.URI
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeMark
import kotlin.time.TimeSource

private const val LOOPBACK_BACKLOG = 50
private const val CRLF = "\r\n"
private const val RESPONSE_PAGE = "<html><body>You can close this tab.</body></html>"
private val WAIT = 5.minutes
private val RESPONSE_HEAD = listOf(
    "HTTP/1.1 200 OK",
    "Content-Type: text/html; charset=UTF-8",
    "Connection: close",
    "",
    "",
).joinToString(CRLF)

@Inject
internal class LoopbackServer {

    fun awaitCallback(
        urlFor: (redirectUri: String) -> String,
        openBrowser: (URI) -> Unit,
    ): Result<BrowserResponse> =
        try {
            ServerSocket(0, LOOPBACK_BACKLOG, InetAddress.getLoopbackAddress()).use { server ->
                val deadline = TimeSource.Monotonic.markNow() + WAIT
                val redirectUri = URI(
                    "http",
                    null,
                    server.inetAddress.hostAddress,
                    server.localPort,
                    null,
                    null,
                    null,
                ).toString()
                openBrowser(URI(urlFor(redirectUri)))
                val callback = generateSequence { server.acceptRequest(deadline) }
                    .firstNotNullOf { it.getOrNull()?.takeIf(LoopbackRequest::isCallback) }
                Result.success(BrowserResponse(redirectUri, redirectUri + callback.path))
            }
        } catch (_: SocketTimeoutException) {
            Result.failure(GoogleException.NoAccess())
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: UnsupportedOperationException) {
            Result.failure(e)
        }

    private fun ServerSocket.acceptRequest(deadline: TimeMark): Result<LoopbackRequest> {
        soTimeout = (-deadline.elapsedNow()).inWholeMilliseconds.coerceAtLeast(1L).toInt()
        return accept().use { socket ->
            LoopbackRequest.readFrom(socket).onSuccess { request ->
                if (request.isCallback) {
                    socket.getOutputStream()
                        .write((RESPONSE_HEAD + RESPONSE_PAGE).encodeToByteArray())
                }
            }
        }
    }
}
