package by.overpas.mauth.eval

import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals

class SkillsUsedTest {

    private val sut = Execution::skillsUsed

    @Test
    fun `the skills used are the distinct Skill tool calls`() {
        val expected = listOf("code-conventions", "kotlin-api-design")
        val events = """
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Skill","input":{"skill":"code-conventions"}}]}}
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Read","input":{"file_path":"/wt/a.kt"}}]}}
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Skill","input":{"skill":"kotlin-api-design"}}]}}
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Skill","input":{"skill":"code-conventions"}}]}}
        """.trimIndent().events()
        val execution = Execution(
            output = JsonObject(emptyMap()),
            events = events,
            worktree = "/wt",
            base = "base",
        )

        val skills = sut(execution)

        assertEquals(expected, skills)
    }
}
