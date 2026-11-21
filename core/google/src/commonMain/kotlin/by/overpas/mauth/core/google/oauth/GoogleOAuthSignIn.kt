package by.overpas.mauth.core.google.oauth

import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.core.google.GoogleSignIn
import by.overpas.mauth.core.google.oauth.response.BrowserResponse
import by.overpas.mauth.core.google.oauth.response.TokenResponse
import by.overpas.mauth.core.kotlinx.result.flatMap
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private val EXPIRY_MARGIN = 60.seconds

internal class GoogleOAuthSignIn(
    private val tokenApi: GoogleTokenApi,
    private val browser: BrowserAuthorizer,
    private val tokens: RefreshTokenStore,
    private val clientId: String,
    private val authorizeUrl: String,
    private val currentTime: () -> Instant,
) : GoogleSignIn {

    private val mutex = Mutex()
    private var cached: CachedToken? = null

    override val isUiRequired: Boolean = false

    override suspend fun begin(loginHint: String?): Result<String> =
        if (clientId.isEmpty()) {
            Result.failure(GoogleException.NoAccess())
        } else {
            val session = AuthorizationSession.start(loginHint)
            browser
                .authorize { redirectUri ->
                    session.url(
                        authorizeUrl = authorizeUrl,
                        clientId = clientId,
                        redirectUri = redirectUri,
                    )
                }
                .fold(
                    onSuccess = { response ->
                        codeOf(
                            response,
                            session.state,
                        ).map { code -> code to response }
                    },
                    onFailure = { Result.failure(GoogleException.NoAccess()) },
                )
                .flatMap { (code, response) ->
                    tokenApi.exchange(
                        code = code,
                        verifier = session.verifier,
                        redirectUri = response.redirectUri,
                    )
                }
                .flatMap { token ->
                    token.refreshToken?.let {
                        Result.success(
                            token,
                        )
                    } ?: noAccess()
                }
                .flatMap { token ->
                    tokenApi
                        .emailOf(accessToken = token.accessToken, idToken = token.idToken)
                        .onSuccess { mutex.withLock { remember(token) } }
                }
        }

    override suspend fun finish(accessToken: String): Result<String> =
        noAccess()

    override suspend fun accessToken(): Result<String> =
        mutex.withLock {
            val valid = cached?.takeIf { it.expiresAt > currentTime() }
            if (valid != null) {
                Result.success(valid.value)
            } else {
                refresh()
            }
        }

    override suspend fun clear() {
        tokens.clear()
        mutex.withLock { cached = null }
    }

    private suspend fun refresh(): Result<String> {
        val refreshToken = tokens.read().getOrNull()
        val result = if (refreshToken == null) noAccess() else tokenApi.refresh(refreshToken)
        return result
            .onFailure { failure ->
                if (failure is GoogleException.NoAccess) {
                    tokens.clear()
                }
            }
            .map { token -> remember(token) }
    }

    private suspend fun remember(token: TokenResponse): String {
        token.refreshToken?.let { refreshToken -> tokens.write(refreshToken) }
        cached = CachedToken(
            value = token.accessToken,
            expiresAt = currentTime() + token.expiresIn.seconds - EXPIRY_MARGIN,
        )
        return token.accessToken
    }

    private fun codeOf(
        response: BrowserResponse,
        state: String,
    ): Result<String> {
        val parameters = response.callbackUrl.queryParameters()
        val code = parameters["code"]
        return if (code != null && parameters["state"] == state) {
            Result.success(
                code,
            )
        } else {
            noAccess()
        }
    }

    private fun <T> noAccess(): Result<T> =
        Result.failure(GoogleException.NoAccess())
}
