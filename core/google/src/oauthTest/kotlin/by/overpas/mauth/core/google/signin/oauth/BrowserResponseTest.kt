package by.overpas.mauth.core.google.signin.oauth

import kotlin.test.Test
import kotlin.test.assertEquals

internal class BrowserResponseTest {

    @Test
    fun `the text form of a browser response does not hold the code`() {
        val sut = BrowserResponse(
            redirectUri = "http://127.0.0.1:5000",
            callbackUrl = "http://127.0.0.1:5000/?code=hidden",
        )

        val text = sut.toString()

        assertEquals("BrowserResponse(redacted)", text)
    }
}
