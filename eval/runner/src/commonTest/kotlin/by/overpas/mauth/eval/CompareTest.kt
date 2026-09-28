package by.overpas.mauth.eval

import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals

class CompareTest {

    private val sut = Expected::compare

    @Test
    fun `the comparison holds the expected and the actual values of the rep`() {
        val expected = ExpectationResult(
            rep = 2,
            skillsUsed = Comparison(expected = listOf("kotlin-api-design"), actual = listOf("code-conventions")),
            filesRead = Comparison(expected = listOf("a.kt"), actual = listOf("b.kt")),
        )
        val events = """
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Skill","input":{"skill":"code-conventions"}}]}}
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Read","input":{"file_path":"/wt/b.kt"}}]}}
        """.trimIndent().events()
        val execution = Execution(output = JsonObject(emptyMap()), events = events, worktree = "/wt", base = "base")
        val expectation = Expected(skillsUsed = listOf("kotlin-api-design"), filesRead = listOf("a.kt"))

        val result = sut(expectation, 2, execution)

        assertEquals(expected, result)
    }
}
