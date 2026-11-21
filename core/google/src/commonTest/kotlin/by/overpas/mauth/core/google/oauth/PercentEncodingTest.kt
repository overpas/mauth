package by.overpas.mauth.core.google.oauth

import by.overpas.mauth.core.google.oauth.request.toFormBody
import kotlin.test.Test
import kotlin.test.assertEquals

internal class PercentEncodingTest {

    @Test
    fun `reserved characters are percent encoded`() {
        val sut = "a b+c&d=e/fé~-._"
        val expected = "a%20b%2Bc%26d%3De%2Ff%C3%A9~-._"

        val actual = sut.percentEncode()

        assertEquals(expected, actual)
    }

    @Test
    fun `percent encoded text is decoded`() {
        val sut = "a%20b%2Bc%26d%3De%2Ff%C3%A9"
        val expected = "a b+c&d=e/fé"

        val actual = sut.percentDecode()

        assertEquals(expected, actual)
    }

    @Test
    fun `a plus is a space in a query`() {
        val sut = "a+b"
        val expected = "a b"

        val actual = sut.percentDecode()

        assertEquals(expected, actual)
    }

    @Test
    fun `a form body joins encoded pairs`() {
        val sut = linkedMapOf("a" to "1 2", "b" to "&")
        val expected = "a=1%202&b=%26"

        val actual = sut.toFormBody()

        assertEquals(expected, actual)
    }

    @Test
    fun `query parameters are read from a callback url`() {
        val sut = "http://127.0.0.1:5000/?code=4%2Fabc&state=xyz#fragment"
        val expected = mapOf("code" to "4/abc", "state" to "xyz")

        val actual = sut.queryParameters()

        assertEquals(expected, actual)
    }

    @Test
    fun `a url without a query has no parameters`() {
        val sut = "http://127.0.0.1:5000/"
        val expected = emptyMap<String, String>()

        val actual = sut.queryParameters()

        assertEquals(expected, actual)
    }
}
