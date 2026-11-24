package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.account.AccessToken
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

internal class CachedTokenTest {

    @Test
    fun `the text form of a cached token does not hold the access token`() {
        val sut = CachedToken(
            accessToken = AccessToken("hidden"),
            expiresAt = Instant.fromEpochSeconds(1_000_000L),
        )

        val text = sut.toString()

        assertEquals(
            "CachedToken(accessToken=AccessToken(redacted), expiresAt=1970-01-12T13:46:40Z)",
            text,
        )
    }
}
