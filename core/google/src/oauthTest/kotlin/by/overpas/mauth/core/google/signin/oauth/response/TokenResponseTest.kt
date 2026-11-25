package by.overpas.mauth.core.google.signin.oauth.response

import kotlin.test.Test
import kotlin.test.assertEquals

internal class TokenResponseTest {

    @Test
    fun `the text form of a token response holds no token`() {
        val sut = TokenResponse(
            accessToken = "hidden access",
            refreshToken = "hidden refresh",
            idToken = "hidden id",
        )

        val text = sut.toString()

        assertEquals("TokenResponse(redacted)", text)
    }
}
