package by.overpas.mauth.core.google.url

import kotlin.test.Test
import kotlin.test.assertEquals

internal class PercentDecodeTest {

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
}
