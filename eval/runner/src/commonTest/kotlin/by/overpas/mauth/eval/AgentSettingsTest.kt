package by.overpas.mauth.eval

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AgentSettingsTest {

    private val project = "mktemp -d".execOrThrow()

    private val sut = ::agentSettings

    init {
        "mkdir -p ${"$project/src".quoted()} ${"$project/.claude/worktrees/eval-x".quoted()}"
            .execOrThrow()
        "touch ${"$project/AGENTS.md".quoted()} ${"$project/.claude/settings.json".quoted()}"
            .execOrThrow()
    }

    @AfterTest
    fun tearDown() {
        "rm -rf ${project.quoted()}".exec()
    }

    @Test
    fun `the project is denied except the claude worktrees`() {
        val expected = listOf(
            "/$project/.claude/settings.json",
            "/$project/AGENTS.md",
            "/$project/src/**",
        )
            .flatMap { path -> listOf("Edit($path)", "Write($path)", "NotebookEdit($path)") }
            .toSet()

        val settings = Json.parseToJsonElement(sut(project)).jsonObject
        val deny = settings.getValue("permissions").jsonObject.getValue("deny").jsonArray
            .map { it.jsonPrimitive.content }
            .toSet()

        assertEquals(expected, deny)
    }

    @Test
    fun `the worktree starts at the local head`() {
        val settings = Json.parseToJsonElement(sut(project)).jsonObject
        val baseRef = settings.getValue("worktree").jsonObject
            .getValue("baseRef")
            .jsonPrimitive
            .content

        assertEquals("head", baseRef)
    }
}
