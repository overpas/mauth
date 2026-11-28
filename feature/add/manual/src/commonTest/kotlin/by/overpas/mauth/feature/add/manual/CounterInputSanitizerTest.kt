package by.overpas.mauth.feature.add.manual

import kotlin.test.Test
import kotlin.test.assertEquals

class CounterInputSanitizerTest {

    private val sut = CounterInputSanitizer

    @Test
    fun `single digit is a number`() {
        val expected = CounterInput.Accepted(5L)

        val input = sut.sanitize("5")

        assertEquals(expected, input)
    }

    @Test
    fun `several digits are a number`() {
        val expected = CounterInput.Accepted(123L)

        val input = sut.sanitize("123")

        assertEquals(expected, input)
    }

    @Test
    fun `lone zero is a number`() {
        val expected = CounterInput.Accepted(0L)

        val input = sut.sanitize("0")

        assertEquals(expected, input)
    }

    @Test
    fun `number above 2147483647 is discarded`() {
        val input = sut.sanitize("2147483648")

        assertEquals(CounterInput.Discarded, input)
    }

    @Test
    fun `2147483647 is a number`() {
        val expected = CounterInput.Accepted(2_147_483_647L)

        val input = sut.sanitize("2147483647")

        assertEquals(expected, input)
    }

    @Test
    fun `largest Long is discarded`() {
        val input = sut.sanitize("9223372036854775807")

        assertEquals(CounterInput.Discarded, input)
    }

    @Test
    fun `empty input gives 0`() {
        val expected = CounterInput.Accepted(0L)

        val input = sut.sanitize("")

        assertEquals(expected, input)
    }

    @Test
    fun `digit typed after a lone zero replaces it`() {
        val expected = CounterInput.Accepted(5L)

        val input = sut.sanitize("05")

        assertEquals(expected, input)
    }

    @Test
    fun `several leading zeroes are absorbed`() {
        val expected = CounterInput.Accepted(7L)

        val input = sut.sanitize("007")

        assertEquals(expected, input)
    }

    @Test
    fun `repeated zeroes are a zero`() {
        val expected = CounterInput.Accepted(0L)

        val input = sut.sanitize("00")

        assertEquals(expected, input)
    }

    @Test
    fun `blank input is discarded`() {
        val input = sut.sanitize("   ")

        assertEquals(CounterInput.Discarded, input)
    }

    @Test
    fun `letters are discarded`() {
        val input = sut.sanitize("abc")

        assertEquals(CounterInput.Discarded, input)
    }

    @Test
    fun `digits followed by a letter are discarded`() {
        val input = sut.sanitize("12a")

        assertEquals(CounterInput.Discarded, input)
    }

    @Test
    fun `digits separated by a space are discarded`() {
        val input = sut.sanitize("1 234")

        assertEquals(CounterInput.Discarded, input)
    }

    @Test
    fun `decimal fraction is discarded`() {
        val input = sut.sanitize("1.5")

        assertEquals(CounterInput.Discarded, input)
    }

    @Test
    fun `lone dot is discarded`() {
        val input = sut.sanitize(".")

        assertEquals(CounterInput.Discarded, input)
    }

    @Test
    fun `trailing dot is discarded`() {
        val input = sut.sanitize("12.")

        assertEquals(CounterInput.Discarded, input)
    }

    @Test
    fun `negative number is discarded`() {
        val input = sut.sanitize("-1")

        assertEquals(CounterInput.Discarded, input)
    }

    @Test
    fun `explicitly positive number is discarded`() {
        val input = sut.sanitize("+1")

        assertEquals(CounterInput.Discarded, input)
    }

    @Test
    fun `number too large for Long is discarded`() {
        val input = sut.sanitize("9223372036854775808")

        assertEquals(CounterInput.Discarded, input)
    }
}
