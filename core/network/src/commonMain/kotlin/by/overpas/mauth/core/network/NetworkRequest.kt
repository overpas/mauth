package by.overpas.mauth.core.network

data class NetworkRequest(
    val method: NetworkMethod,
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val body: String? = null,
)
