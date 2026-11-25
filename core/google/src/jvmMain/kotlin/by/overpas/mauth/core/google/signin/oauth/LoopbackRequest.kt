package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.url.queryParameters
import java.io.IOException
import java.net.Socket

private const val READ_TIMEOUT_MILLIS = 1_000

internal class LoopbackRequest private constructor(val path: String) {

    val isCallback: Boolean = path.queryParameters().keys.any { it == "code" || it == "error" }

    companion object {

        fun readFrom(socket: Socket): Result<LoopbackRequest> =
            try {
                socket.soTimeout = READ_TIMEOUT_MILLIS
                val requestLine = socket.getInputStream().bufferedReader().readLine().orEmpty()
                Result.success(LoopbackRequest(requestLine.split(' ').getOrElse(1) { "/" }))
            } catch (e: IOException) {
                Result.failure(e)
            }
    }
}
