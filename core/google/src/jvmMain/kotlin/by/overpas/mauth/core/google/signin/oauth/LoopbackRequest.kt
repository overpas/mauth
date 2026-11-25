package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.url.queryParameters
import java.io.IOException
import java.net.Socket

private const val READ_TIMEOUT_MILLIS = 1_000

internal fun Socket.readRequestPath(): Result<String> =
    try {
        soTimeout = READ_TIMEOUT_MILLIS
        val requestLine = getInputStream().bufferedReader().readLine().orEmpty()
        Result.success(requestLine.split(' ').getOrElse(1) { "/" })
    } catch (e: IOException) {
        Result.failure(e)
    }

internal fun String.isCallback(): Boolean =
    queryParameters().keys.any { it == "code" || it == "error" }
