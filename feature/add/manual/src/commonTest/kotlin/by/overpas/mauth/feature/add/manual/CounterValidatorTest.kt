package by.overpas.mauth.feature.add.manual

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CounterValidatorTest {

    private val sut = CounterValidator

    @Test
    fun `counter is valid`() {
        val counter = 42L

        val isValid = sut.isValid(counter)

        assertTrue(isValid)
    }

    @Test
    fun `smallest allowed counter is valid`() {
        val counter = 0L

        val isValid = sut.isValid(counter)

        assertTrue(isValid)
    }

    @Test
    fun `largest allowed counter is valid`() {
        val counter = 2_147_483_647L

        val isValid = sut.isValid(counter)

        assertTrue(isValid)
    }

    @Test
    fun `counter just above the range is not valid`() {
        val counter = 2_147_483_648L

        val isValid = sut.isValid(counter)

        assertFalse(isValid)
    }

    @Test
    fun `counter is negative`() {
        val counter = -1L

        val isValid = sut.isValid(counter)

        assertFalse(isValid)
    }
}
