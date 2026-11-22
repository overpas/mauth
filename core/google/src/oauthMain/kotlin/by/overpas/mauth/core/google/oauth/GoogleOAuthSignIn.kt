package by.overpas.mauth.core.google.oauth

import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.core.google.GoogleSignIn
import by.overpas.mauth.core.google.oauth.response.BrowserResponse
import by.overpas.mauth.core.google.oauth.response.TokenResponse
import by.overpas.mauth.core.kotlinx.result.flatMap
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private val EXPIRY_MARGIN = 60.seconds

@Inject
@SingleIn(AppScope::class)
internal class GoogleOAuthSignIn(
    private val googleTokenApi: GoogleTokenApi,
    private val browserAuthorizer: BrowserAuthorizer,
    private val refreshTokenStore: RefreshTokenStore,
    private val oAuthClient: OAuthClient,
    private val googleOAuthUrls: GoogleOAuthUrls,
    private val currentTime: () -> Instant,
) : GoogleSignIn {

    private val mutex = Mutex()
    private var cached: CachedToken? = null

    override val isUiRequired: Boolean = false

    override suspend fun begin(loginHint: String?): Result<String> =
        if (oAuthClient.id.isEmpty()) {
            Result.failure(GoogleException.NoAccess())
        } else {
            val session = AuthorizationSession.start(loginHint)
            browserAuthorizer
                .authorize { redirectUri ->
                    session.url(
                        authorizeUrl = googleOAuthUrls.authorize,
                        clientId = oAuthClient.id,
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
                    googleTokenApi.exchange(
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
                    googleTokenApi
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
        refreshTokenStore.clear()
        mutex.withLock { cached = null }
    }

    private suspend fun refresh(): Result<String> {
        val refreshToken = refreshTokenStore.read().getOrNull()
        val result = if (refreshToken == null) noAccess() else googleTokenApi.refresh(refreshToken)
        return result
            .onFailure { failure ->
                if (failure is GoogleException.NoAccess) {
                    refreshTokenStore.clear()
                }
            }
            .map { token -> remember(token) }
    }

    private suspend fun remember(token: TokenResponse): String {
        token.refreshToken?.let { refreshToken -> refreshTokenStore.write(refreshToken) }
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
