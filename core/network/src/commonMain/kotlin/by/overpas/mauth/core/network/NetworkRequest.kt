package by.overpas.mauth.core.network

import io.ktor.http.parseUrl

data class NetworkRequest(
    val method: NetworkMethod,
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val body: String? = null,
) {

    override fun toString(): String {
        val target = parseUrl(url)?.let { parsed -> parsed.host + parsed.encodedPath }
        return "NetworkRequest($method ${target ?: "redacted"})"
    }
}
