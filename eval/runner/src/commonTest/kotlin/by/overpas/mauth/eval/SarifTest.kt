package by.overpas.mauth.eval

import kotlin.test.Test
import kotlin.test.assertEquals

class SarifTest {

    private val sut = ::countSarifResults

    @Test
    fun `a report without runs has no results`() {
        val expected = 0L
        val sarif = """{"runs":[]}"""

        val count = sut(sarif)

        assertEquals(expected, count)
    }

    @Test
    fun `results of all runs count`() {
        val expected = 3L
        val sarif = """{"runs":[{"results":[{},{}]},{"results":[{}]}]}"""

        val count = sut(sarif)

        assertEquals(expected, count)
    }

    @Test
    fun `a suppressed result does not count`() {
        val expected = 1L
        val sarif = """{"runs":[{"results":[{"suppressions":[{"kind":"inSource"}]},{"suppressions":[]}]}]}"""

        val count = sut(sarif)

        assertEquals(expected, count)
    }
}
