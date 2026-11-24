package by.overpas.mauth.core.google.signin.oauth

import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.SHA256
import dev.whyoleg.cryptography.random.CryptographyRandom

private const val RANDOM_BYTES = 32

internal fun randomUrlSafeString(): String =
    CryptographyRandom.nextBytes(RANDOM_BYTES).base64UrlEncode()

internal suspend fun codeChallenge(verifier: String): String =
    CryptographyProvider.Default.get(SHA256)
        .hasher()
        .hash(verifier.encodeToByteArray())
        .base64UrlEncode()
