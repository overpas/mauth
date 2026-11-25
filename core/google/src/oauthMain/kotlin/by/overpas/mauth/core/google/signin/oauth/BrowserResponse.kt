package by.overpas.mauth.core.google.signin.oauth

internal data class BrowserResponse(
    val redirectUri: String,
    val callbackUrl: String,
) {

    override fun toString(): String =
        "BrowserResponse(redacted)"
}
