package by.overpas.mauth.core.google.signin.oauth

import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.SHA256
import dev.whyoleg.cryptography.random.CryptographyRandom
import kotlin.io.encoding.Base64

private const val RANDOM_BYTES = 32

private val base64Url = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT)

internal fun randomUrlSafeString(): String =
    base64Url.encode(CryptographyRandom.nextBytes(RANDOM_BYTES))

internal suspend fun codeChallenge(verifier: String): String =
    base64Url.encode(
        CryptographyProvider.Default.get(SHA256).hasher().hash(verifier.encodeToByteArray()),
    )
