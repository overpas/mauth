package by.overpas.mauth.core.network

sealed class NetworkException(
    message: String?,
    cause: Throwable?,
) : Exception(message, cause) {

    class NoConnection(cause: Throwable?) : NetworkException("No connection", cause)

    class Timeout(cause: Throwable?) : NetworkException("Timeout", cause)

    class Unknown(cause: Throwable?) : NetworkException("Unknown", cause)

    class Http(
        val status: Int,
        val body: String,
    ) : NetworkException("HTTP $status", null)
}
