package by.overpas.mauth.core.google.signin.oauth

internal data class OAuthClientCredentials(
    val id: String,
    val secret: String?,
) {

    override fun toString(): String =
        "OAuthClientCredentials(redacted)"
}
