package by.overpas.mauth.eval

import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals

class FilesReadTest {

    private val sut = Execution::filesRead

    @Test
    fun `a file read in the worktree is relative to the worktree`() {
        val expected = listOf("eval/sample/Note.kt")
        val events = """
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Read","input":{"file_path":"/wt/eval/sample/Note.kt"}}]}}
        """.trimIndent().events()
        val execution = Execution(
            output = JsonObject(emptyMap()),
            events = events,
            worktree = "/wt",
            base = "base",
        )

        val files = sut(execution)

        assertEquals(expected, files)
    }

    @Test
    fun `a file read outside the worktree keeps its absolute path`() {
        val expected = listOf("/other/Note.kt")
        val events = """
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Read","input":{"file_path":"/other/Note.kt"}}]}}
        """.trimIndent().events()
        val execution = Execution(
            output = JsonObject(emptyMap()),
            events = events,
            worktree = "/wt",
            base = "base",
        )

        val files = sut(execution)

        assertEquals(expected, files)
    }

    @Test
    fun `a file read two times counts one time`() {
        val expected = listOf("a.kt")
        val events = """
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Read","input":{"file_path":"/wt/a.kt"}}]}}
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Read","input":{"file_path":"/wt/a.kt"}}]}}
        """.trimIndent().events()
        val execution = Execution(
            output = JsonObject(emptyMap()),
            events = events,
            worktree = "/wt",
            base = "base",
        )

        val files = sut(execution)

        assertEquals(expected, files)
    }

    @Test
    fun `a file in a Bash grep is not a file read`() {
        val expected = emptyList<String>()
        val events = """
            {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Bash","input":{"command":"grep x /wt/a.kt"}}]}}
        """.trimIndent().events()
        val execution = Execution(
            output = JsonObject(emptyMap()),
            events = events,
            worktree = "/wt",
            base = "base",
        )

        val files = sut(execution)

        assertEquals(expected, files)
    }

    @Test
    fun `a file read by a Bash cat is relative to the worktree`() {
        val expected = listOf("eval/sample/Note.kt")
        val events = """
            {"type":"assistant","message":{"content":[{"type":"tool_use","id":"t1","name":"Bash","input":{"command":"cat eval/sample/Note.kt"}}]}}
            {"type":"user","message":{"content":[{"type":"tool_result","tool_use_id":"t1","is_error":false,"content":"text"}]}}
        """.trimIndent().events()
        val execution = Execution(
            output = JsonObject(emptyMap()),
            events = events,
            worktree = "/wt",
            base = "base",
        )

        val files = sut(execution)

        assertEquals(expected, files)
    }

    @Test
    fun `a blocked Bash call reads no files`() {
        val expected = emptyList<String>()
        val events = """
            {"type":"assistant","message":{"content":[{"type":"tool_use","id":"t1","name":"Bash","input":{"command":"cat a.kt"}}]}}
            {"type":"user","message":{"content":[{"type":"tool_result","tool_use_id":"t1","is_error":true,"content":"This command is too complex to verify"}]}}
        """.trimIndent().events()
        val execution = Execution(
            output = JsonObject(emptyMap()),
            events = events,
            worktree = "/wt",
            base = "base",
        )

        val files = sut(execution)

        assertEquals(expected, files)
    }

    @Test
    fun `a Bash call that exits with an error still reads its files`() {
        val expected = listOf("a.kt")
        val events = """
            {"type":"assistant","message":{"content":[{"type":"tool_use","id":"t1","name":"Bash","input":{"command":"cat a.kt; false"}}]}}
            {"type":"user","message":{"content":[{"type":"tool_result","tool_use_id":"t1","is_error":true,"content":"Exit code 1"}]}}
        """.trimIndent().events()
        val execution = Execution(
            output = JsonObject(emptyMap()),
            events = events,
            worktree = "/wt",
            base = "base",
        )

        val files = sut(execution)

        assertEquals(expected, files)
    }
}
