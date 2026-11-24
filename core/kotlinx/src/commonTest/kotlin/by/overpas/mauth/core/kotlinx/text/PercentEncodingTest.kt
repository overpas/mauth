package by.overpas.mauth.core.kotlinx.text

import kotlin.test.Test
import kotlin.test.assertEquals

internal class PercentEncodingTest {

    @Test
    fun `reserved characters are percent encoded`() {
        val sut = "a b+c&d=e/fé~-._"
        val expected = "a%20b%2Bc%26d%3De%2Ff%C3%A9~-._"

        val actual = sut.percentEncoded()

        assertEquals(expected, actual)
    }
}
