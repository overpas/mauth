package by.overpas.mauth.eval

import kotlin.test.Test
import kotlin.test.assertEquals

class BashFilesReadTest {

    private val sut = ::bashFilesRead

    @Test
    fun `cat reads each file operand relative to the working directory`() {
        val expected = listOf("/wt/a.kt", "/wt/b.kt")
        val commands = listOf("cat a.kt b.kt")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `a cd changes the working directory of the next commands`() {
        val expected = listOf("/wt/eval/sample/README.md", "/wt/.claude/rules.md")
        val commands = listOf("cd eval/sample && cat README.md", "cd ../../.claude; cat rules.md")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `a for loop variable expands to the literal words of the loop`() {
        val expected = listOf("/wt/a.kt", "/wt/b.kt")
        val commands = listOf(
            """for f in a.kt b.kt ${'$'}(find . -name '*.sq') *.swift; do echo "=== ${'$'}f"; cat "${'$'}f"; done""",
        )

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `a brace list expands to a file for each alternative`() {
        val expected = listOf("/wt/refs/coding.md", "/wt/refs/testing.md")
        val commands = listOf("cat refs/{coding,testing}.md")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `a brace list expands before the variables in it`() {
        val expected = listOf("/wt/refs/a.md", "/wt/refs/b.md", "/wt/refs/x/c.md")
        val commands = listOf("D=refs; cat ${'$'}D/{a,b}.md ${'$'}{D}/x/c.md")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `nested brace lists expand to every combination`() {
        val expected = listOf("/wt/a.kt", "/wt/b1.kt", "/wt/b2.kt")
        val commands = listOf("cat {a,b{1,2}}.kt")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `a brace without a comma is a literal word`() {
        val expected = listOf("/wt/{a}.kt")
        val commands = listOf("cat {a}.kt")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `head and tail skip the value of a count option`() {
        val expected = listOf("/wt/a.kt", "/wt/b.kt")
        val commands = listOf("head -n 20 a.kt | tail -5 b.kt")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `sed skips its script and reads the files after it`() {
        val expected = listOf("/wt/a.kt")
        val commands = listOf("sed -n '1,20p' a.kt 2>/dev/null")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `sed in place is an edit and not a read`() {
        val expected = emptyList<String>()
        val commands = listOf("sed -i '' 's/a/b/' a.kt")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `cat to a heredoc writes a file and its body is not a command`() {
        val expected = emptyList<String>()
        val commands = listOf("cat > a.kt <<'EOF'\ncat b.kt\nEOF")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `an absolute path is kept and redirections are not files`() {
        val expected = listOf("/other/a.kt")
        val commands = listOf("cat /other/a.kt > out.txt 2>&1")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `a relative path after an unknown cd is not counted`() {
        val expected = emptyList<String>()
        val commands = listOf("cd ~/projects && cat a.kt")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `grep does not read files`() {
        val expected = emptyList<String>()
        val commands = listOf("grep -n foo a.kt")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `a shell variable expands inside a path`() {
        val expected = listOf("/wt/refs/coding.md", "/wt/refs/testing.md")
        val commands = listOf("S=refs; cat ${'$'}S/coding.md ${'$'}{S}/testing.md")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `a shell variable does not outlive its Bash call`() {
        val expected = emptyList<String>()
        val commands = listOf("S=refs", "cat ${'$'}S/coding.md")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `a shell variable does not reach the commands before its assignment`() {
        val expected = listOf("/wt/refs/testing.md")
        val commands = listOf("cat ${'$'}S/coding.md; S=refs; cat ${'$'}S/testing.md")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }

    @Test
    fun `a for loop variable expands inside a path`() {
        val expected = listOf("/wt/refs/a.md", "/wt/refs/b.md")
        val commands = listOf("for f in a b; do cat refs/${'$'}f.md; done")

        val files = sut(commands, "/wt")

        assertEquals(expected, files)
    }
}
