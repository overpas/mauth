package by.overpas.mauth.core.google.oauth

import by.overpas.mauth.core.google.AccessToken
import kotlin.time.Instant

internal data class CachedToken(
    val accessToken: AccessToken,
    val expiresAt: Instant,
)
