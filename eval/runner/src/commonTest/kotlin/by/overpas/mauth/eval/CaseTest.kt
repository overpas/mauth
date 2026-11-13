package by.overpas.mauth.eval

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class CaseTest {

    private val sut = { text: String -> Json.decodeFromString<Case>(text) }

    @Test
    fun `a case without expected decodes with no expected`() {
        val expected = Case(id = "case_1", input = "input", expected = null)
        val text = """{"id":"case_1","input":"input"}"""

        val case = sut(text)

        assertEquals(expected, case)
    }

    @Test
    fun `a case with expected decodes the skills and the files`() {
        val expected = Expected(skillsUsed = listOf("a"), filesRead = listOf("b.kt"))
        val text =
            """{"id":"case_1","input":"input","expected":{"skillsUsed":["a"],"filesRead":["b.kt"]}}"""

        val case = sut(text)

        assertEquals(expected, case.expected)
    }
}
