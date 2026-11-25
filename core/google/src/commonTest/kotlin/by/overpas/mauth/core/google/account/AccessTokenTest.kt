package by.overpas.mauth.core.google.account

import kotlin.test.Test
import kotlin.test.assertEquals

internal class AccessTokenTest {

    @Test
    fun `the text form of an access token does not hold it`() {
        val sut = AccessToken("hidden")

        val text = sut.toString()

        assertEquals("AccessToken(redacted)", text)
    }
}
