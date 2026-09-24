package by.overpas.mauth.eval

import kotlin.test.Test
import kotlin.test.assertEquals

class SuppressionsTest {

    private val sut = ::countSuppressions

    @Test
    fun `an added suppression counts its rule ids`() {
        val expected = 2L
        val diff = """+@Suppress("MagicNumber", "LongMethod")"""

        val count = sut(diff)

        assertEquals(expected, count)
    }

    @Test
    fun `a file suppression counts`() {
        val expected = 1L
        val diff = """+@file:Suppress("TooManyFunctions")"""

        val count = sut(diff)

        assertEquals(expected, count)
    }

    @Test
    fun `a SuppressWarnings annotation counts`() {
        val expected = 1L
        val diff = """+    @SuppressWarnings("unused")"""

        val count = sut(diff)

        assertEquals(expected, count)
    }

    @Test
    fun `a removed suppression does not count`() {
        val expected = 0L
        val diff = """-@Suppress("MagicNumber")"""

        val count = sut(diff)

        assertEquals(expected, count)
    }

    @Test
    fun `a file header does not count`() {
        val expected = 0L
        val diff = """+++ b/@Suppress("MagicNumber").kt"""

        val count = sut(diff)

        assertEquals(expected, count)
    }

    @Test
    fun `an added line without a suppression does not count`() {
        val expected = 0L
        val diff = "+val suppress = \"MagicNumber\""

        val count = sut(diff)

        assertEquals(expected, count)
    }
}
