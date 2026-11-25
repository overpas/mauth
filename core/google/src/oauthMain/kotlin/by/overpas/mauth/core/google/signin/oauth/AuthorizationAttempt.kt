package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.url.formEncoded

internal class AuthorizationAttempt(
    val verifier: String,
    val state: String,
    private val challenge: String,
    private val loginHint: String?,
) {

    fun url(
        googleOAuthConfig: GoogleOAuthConfig,
        clientId: String,
        redirectUri: String,
    ): String {
        val parameters = buildMap {
            put("response_type", "code")
            put("client_id", clientId)
            put("redirect_uri", redirectUri)
            put("scope", "${googleOAuthConfig.driveScope} ${googleOAuthConfig.accountScopes}")
            put("code_challenge", challenge)
            put("code_challenge_method", "S256")
            put("state", state)
            put("access_type", "offline")
            put("prompt", "consent")
            loginHint?.let { put("login_hint", it) }
        }
        return "${googleOAuthConfig.authorizeUrl}?${parameters.formEncoded()}"
    }

    companion object {

        suspend fun create(loginHint: String?): AuthorizationAttempt {
            val verifier = randomUrlSafeString()
            return AuthorizationAttempt(
                verifier = verifier,
                state = randomUrlSafeString(),
                challenge = codeChallenge(verifier),
                loginHint = loginHint,
            )
        }
    }
}
