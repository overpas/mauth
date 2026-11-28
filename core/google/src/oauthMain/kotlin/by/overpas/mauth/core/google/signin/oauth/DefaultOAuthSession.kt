package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.google.signin.oauth.response.TokenResponse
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
internal class DefaultOAuthSession(
    private val googleTokenApi: GoogleTokenApi,
    private val refreshTokenStore: RefreshTokenStore,
    private val currentTime: () -> Instant,
) : OAuthSession {

    private val mutex = Mutex()
    private var cached: CachedToken? = null

    override suspend fun start(token: TokenResponse) {
        mutex.withLock { remember(token) }
    }

    override suspend fun accessToken(): Result<AccessToken> =
        mutex.withLock {
            val valid = cached?.takeIf { it.expiresAt > currentTime() }
            if (valid != null) {
                Result.success(valid.accessToken)
            } else {
                refresh()
            }
        }

    override suspend fun invalidate(accessToken: AccessToken) {
        mutex.withLock { cached = cached?.takeIf { it.accessToken != accessToken } }
    }

    override suspend fun end() {
        refreshTokenStore.clear()
        mutex.withLock { cached = null }
    }

    private suspend fun refresh(): Result<AccessToken> {
        val refreshToken = refreshTokenStore.read().getOrNull()
        val result = if (refreshToken == null) {
            Result.failure(GoogleException.NoAccess())
        } else {
            googleTokenApi.refresh(refreshToken)
                .onFailure { failure ->
                    if (failure is GoogleException.NoAccess) {
                        refreshTokenStore.clear()
                    }
                }
        }
        return result.map { token -> remember(token) }
    }

    private suspend fun remember(token: TokenResponse): AccessToken {
        token.refreshToken?.let { refreshToken -> refreshTokenStore.write(refreshToken) }
        val accessToken = AccessToken(token.accessToken)
        cached = CachedToken(
            accessToken = accessToken,
            expiresAt = currentTime() + token.expiresIn.seconds - EXPIRY_MARGIN,
        )
        return accessToken
    }
}
