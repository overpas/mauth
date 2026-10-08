package by.overpas.mauth.feature.accounts.list

import kotlin.test.Test
import kotlin.test.assertEquals

class CodeGroupingTest {

    private val sut: (String) -> String = ::groupCode

    @Test
    fun `six digits are split into two equal groups`() {
        val expected = "482 913"

        val actual = sut("482913")

        assertEquals(expected, actual)
    }

    @Test
    fun `eight digits are split into two equal groups`() {
        val expected = "3907 1152"

        val actual = sut("39071152")

        assertEquals(expected, actual)
    }

    @Test
    fun `an odd number of digits puts the shorter group first`() {
        val expected = "123 4567"

        val actual = sut("1234567")

        assertEquals(expected, actual)
    }

    @Test
    fun `a single digit stays as is`() {
        val expected = "5"

        val actual = sut("5")

        assertEquals(expected, actual)
    }
}
