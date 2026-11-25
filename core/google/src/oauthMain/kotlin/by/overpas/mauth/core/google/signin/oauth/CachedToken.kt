package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.account.AccessToken
import kotlin.time.Instant

internal data class CachedToken(
    val accessToken: AccessToken,
    val expiresAt: Instant,
)
