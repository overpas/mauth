package by.overpas.mauth.core.google.signin.oauth

import kotlin.test.Test
import kotlin.test.assertEquals

internal class OAuthClientCredentialsTest {

    @Test
    fun `the text form of client credentials does not hold the secret`() {
        val sut = OAuthClientCredentials(id = "client", secret = "hidden")

        val text = sut.toString()

        assertEquals("OAuthClientCredentials(redacted)", text)
    }
}
