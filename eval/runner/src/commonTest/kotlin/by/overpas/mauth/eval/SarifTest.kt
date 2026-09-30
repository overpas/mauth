package by.overpas.mauth.eval

import kotlin.test.Test
import kotlin.test.assertEquals

class SarifTest {

    private val sut = ::countSarifResults

    @Test
    fun `a report without runs has no results`() {
        val expected = 0L
        val sarif = """{"runs":[]}"""

        val count = sut(sarif, setOf("A.kt"))

        assertEquals(expected, count)
    }

    @Test
    fun `results of all runs count`() {
        val expected = 3L
        val result = """{"locations":[{"physicalLocation":{"artifactLocation":{"uri":"A.kt"}}}]}"""
        val sarif = """{"runs":[{"results":[$result,$result]},{"results":[$result]}]}"""

        val count = sut(sarif, setOf("A.kt"))

        assertEquals(expected, count)
    }

    @Test
    fun `a suppressed result does not count`() {
        val expected = 1L
        val location = """"locations":[{"physicalLocation":{"artifactLocation":{"uri":"A.kt"}}}]"""
        val sarif = """{"runs":[{"results":[""" +
            """{"suppressions":[{"kind":"inSource"}],$location},{"suppressions":[],$location}]}]}"""

        val count = sut(sarif, setOf("A.kt"))

        assertEquals(expected, count)
    }

    @Test
    fun `a result in a file that is not given does not count`() {
        val expected = 1L
        val sarif = """{"runs":[{"results":[""" +
            """{"locations":[{"physicalLocation":{"artifactLocation":{"uri":"src/A.kt"}}}]},""" +
            """{"locations":[{"physicalLocation":{"artifactLocation":{"uri":"src/B.kt"}}}]}]}]}"""

        val count = sut(sarif, setOf("src/A.kt"))

        assertEquals(expected, count)
    }

    @Test
    fun `a result without a location does not count`() {
        val expected = 0L
        val sarif = """{"runs":[{"results":[{}]}]}"""

        val count = sut(sarif, setOf("A.kt"))

        assertEquals(expected, count)
    }
}
