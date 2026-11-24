package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.error.GoogleException
import dev.zacsweers.metro.Inject
import java.awt.Desktop
import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.SocketTimeoutException
import java.net.URI

private const val LOOPBACK_BACKLOG = 1
private const val WAIT_MILLIS = 5 * 60 * 1000
private const val CRLF = "\r\n"
private const val RESPONSE_PAGE = "<html><body>You can close this tab.</body></html>"
private val RESPONSE_HEAD = listOf(
    "HTTP/1.1 200 OK",
    "Content-Type: text/html; charset=UTF-8",
    "Connection: close",
    "",
    "",
).joinToString(CRLF)

@Inject
internal class LoopbackServer {

    fun awaitCallback(urlFor: (redirectUri: String) -> String): Result<BrowserResponse> =
        try {
            ServerSocket(0, LOOPBACK_BACKLOG, InetAddress.getLoopbackAddress()).use { server ->
                server.soTimeout = WAIT_MILLIS
                val redirectUri = URI(
                    "http",
                    null,
                    server.inetAddress.hostAddress,
                    server.localPort,
                    null,
                    null,
                    null,
                ).toString()
                Desktop.getDesktop().browse(URI(urlFor(redirectUri)))
                server.accept().use { socket ->
                    val requestLine = socket.getInputStream().bufferedReader().readLine().orEmpty()
                    val path = requestLine.split(' ').getOrElse(1) { "/" }
                    socket.getOutputStream().write(
                        (RESPONSE_HEAD + RESPONSE_PAGE).encodeToByteArray(),
                    )
                    Result.success(BrowserResponse(redirectUri, redirectUri + path))
                }
            }
        } catch (_: SocketTimeoutException) {
            Result.failure(GoogleException.NoAccess())
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: UnsupportedOperationException) {
            Result.failure(e)
        }
}
