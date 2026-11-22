package by.overpas.mauth.core.google.oauth

import by.overpas.mauth.core.google.oauth.request.toFormBody

private const val SCOPES = "https://www.googleapis.com/auth/drive.appdata openid email"

internal class AuthorizationSession(
    val verifier: String,
    val state: String,
    private val challenge: String,
    private val loginHint: String?,
) {

    fun url(
        authorizeUrl: String,
        clientId: String,
        redirectUri: String,
    ): String {
        val parameters = buildMap {
            put("response_type", "code")
            put("client_id", clientId)
            put("redirect_uri", redirectUri)
            put("scope", SCOPES)
            put("code_challenge", challenge)
            put("code_challenge_method", "S256")
            put("state", state)
            put("access_type", "offline")
            put("prompt", "consent")
            loginHint?.let { put("login_hint", it) }
        }
        return "$authorizeUrl?${parameters.toFormBody()}"
    }

    companion object {

        suspend fun start(loginHint: String?): AuthorizationSession {
            val verifier = randomUrlSafeString()
            return AuthorizationSession(
                verifier = verifier,
                state = randomUrlSafeString(),
                challenge = codeChallenge(verifier),
                loginHint = loginHint,
            )
        }
    }
}
