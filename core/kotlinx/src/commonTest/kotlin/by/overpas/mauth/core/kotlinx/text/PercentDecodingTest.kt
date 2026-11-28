package by.overpas.mauth.core.kotlinx.text

import kotlin.test.Test
import kotlin.test.assertEquals

internal class PercentDecodingTest {

    @Test
    fun `percent encoded text is decoded`() {
        val sut = "a%20b%2Bc%26d%3De%2Ff%C3%A9"
        val expected = "a b+c&d=e/fé"

        val actual = sut.percentDecoded(plusAsSpace = true)

        assertEquals(expected, actual)
    }

    @Test
    fun `a plus is a space when asked for`() {
        val sut = "a+b"
        val expected = "a b"

        val actual = sut.percentDecoded(plusAsSpace = true)

        assertEquals(expected, actual)
    }

    @Test
    fun `a plus is kept otherwise`() {
        val sut = "a+b"
        val expected = "a+b"

        val actual = sut.percentDecoded(plusAsSpace = false)

        assertEquals(expected, actual)
    }

    @Test
    fun `an incomplete percent sequence is kept`() {
        val sut = "100%zz%+1%2"
        val expected = "100%zz%+1%2"

        val actual = sut.percentDecoded(plusAsSpace = false)

        assertEquals(expected, actual)
    }

    @Test
    fun `text outside the basic plane is kept`() {
        val sut = "\uD83D\uDD11%20"
        val expected = "\uD83D\uDD11 "

        val actual = sut.percentDecoded(plusAsSpace = false)

        assertEquals(expected, actual)
    }
}
