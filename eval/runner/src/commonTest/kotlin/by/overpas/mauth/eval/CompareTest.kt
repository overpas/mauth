package by.overpas.mauth.eval

import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals

class CompareTest {

    private val sut = Expected::compare

    @Test
    fun `a rep with a missing expected value does not pass`() {
        val expected = ExpectationResult(
            rep = 2,
            isPassed = false,
            skillsUsed = Comparison(
                expected = listOf("kotlin-api-design"),
                actual = listOf("code-conventions"),
            ),
            filesRead = Comparison(expected = listOf("a.kt"), actual = listOf("b.kt")),
        )
        val events = """
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Skill","input":{"skill":"code-conventions"}}]}}
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Read","input":{"file_path":"/wt/b.kt"}}]}}
        """.trimIndent().events()
        val execution = Execution(
            output = JsonObject(emptyMap()),
            events = events,
            worktree = "/wt",
            base = "base",
        )
        val expectation = Expected(
            skillsUsed = listOf("kotlin-api-design"),
            filesRead = listOf("a.kt"),
        )

        val result = sut(expectation, 2, execution)

        assertEquals(expected, result)
    }

    @Test
    fun `a rep whose actual values contain the expected values passes`() {
        val expected = ExpectationResult(
            rep = 1,
            isPassed = true,
            skillsUsed = Comparison(expected = listOf("a"), actual = listOf("b", "a")),
            filesRead = Comparison(expected = emptyList(), actual = listOf("b.kt")),
        )
        val events = """
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Skill","input":{"skill":"b"}}]}}
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Skill","input":{"skill":"a"}}]}}
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Read","input":{"file_path":"/wt/b.kt"}}]}}
        """.trimIndent().events()
        val execution = Execution(
            output = JsonObject(emptyMap()),
            events = events,
            worktree = "/wt",
            base = "base",
        )
        val expectation = Expected(skillsUsed = listOf("a"), filesRead = emptyList())

        val result = sut(expectation, 1, execution)

        assertEquals(expected, result)
    }
}
