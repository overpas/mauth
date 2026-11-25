package by.overpas.mauth.core.google.signin.oauth

internal data class GoogleOAuthConfig(
    val authorizeUrl: String,
    val tokenUrl: String,
    val driveScope: String,
    val accountScopes: String,
)
