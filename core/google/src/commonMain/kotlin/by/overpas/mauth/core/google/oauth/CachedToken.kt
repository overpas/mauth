package by.overpas.mauth.core.google.oauth

import kotlin.time.Instant

internal data class CachedToken(
    val value: String,
    val expiresAt: Instant,
)
