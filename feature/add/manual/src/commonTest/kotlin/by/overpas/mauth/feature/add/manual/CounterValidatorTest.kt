package by.overpas.mauth.feature.add.manual

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CounterValidatorTest {

    private val validator = CounterValidator()

    @Test
    fun `counter is valid`() {
        val counter = 42L

        val error = validator.validate(counter)

        assertNull(error)
    }

    @Test
    fun `smallest allowed counter is valid`() {
        val counter = 0L

        val error = validator.validate(counter)

        assertNull(error)
    }

    @Test
    fun `largest allowed counter is valid`() {
        val counter = 2_147_483_647L

        val error = validator.validate(counter)

        assertNull(error)
    }

    @Test
    fun `counter just above the range is out of range`() {
        val expected = CounterError.OutOfRange(min = 0L, max = 2_147_483_647L)
        val counter = 2_147_483_648L

        val error = validator.validate(counter)

        assertEquals(expected, error)
    }

    @Test
    fun `an out of range counter carries the bounds it was judged against`() {
        val expected = CounterError.OutOfRange(min = 0L, max = 2_147_483_647L)
        val counter = 2_147_483_648L

        val error = validator.validate(counter)

        assertEquals(expected, error)
    }

    @Test
    fun `counter is empty`() {
        val counter = null

        val error = validator.validate(counter)

        assertEquals(CounterError.Empty, error)
    }

    @Test
    fun `counter is negative`() {
        val expected = CounterError.OutOfRange(min = 0L, max = 2_147_483_647L)
        val counter = -1L

        val error = validator.validate(counter)

        assertEquals(expected, error)
    }
}
