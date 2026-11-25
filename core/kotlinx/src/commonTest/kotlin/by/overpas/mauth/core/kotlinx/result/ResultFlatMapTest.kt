package by.overpas.mauth.core.kotlinx.result

import kotlin.test.Test
import kotlin.test.assertEquals

internal class ResultFlatMapTest {

    private val failure = IllegalStateException("first")

    @Test
    fun `a success gives the result of the transform`() {
        val sut = Result.success(2)
        val expected = Result.success(4)

        val actual = sut.flatMap { value -> Result.success(value * 2) }

        assertEquals(expected, actual)
    }

    @Test
    fun `a failure skips the transform`() {
        val sut = Result.failure<Int>(failure)
        val expected = Result.failure<Int>(failure)

        val actual = sut.flatMap { value -> Result.success(value * 2) }

        assertEquals(expected, actual)
    }
}
