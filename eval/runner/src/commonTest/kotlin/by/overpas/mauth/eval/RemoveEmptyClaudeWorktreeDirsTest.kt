package by.overpas.mauth.eval

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class RemoveEmptyClaudeWorktreeDirsTest {

    private val repo = TempGitRepo()

    private val sut = ::removeEmptyClaudeWorktreeDirs

    init {
        listOf(
            "eval-0123abcd-case_1_1/.gradle",
            "eval-0123abcd-case_2_1/build-logic/.gradle",
            "eval-0123abcd-case_3_1/src",
            "my-worktree",
        ).forEach { dir -> "mkdir -p ${claudeWorktreePath(repo.path, dir).quoted()}".execOrThrow() }
        val file = claudeWorktreePath(repo.path, "eval-0123abcd-case_3_1/src/Main.kt")
        "touch ${file.quoted()}".execOrThrow()
    }

    @AfterTest
    fun tearDown() {
        repo.delete()
    }

    @Test
    fun `only the empty eval directories are removed`() {
        sut(repo.path)
        val left = "ls ${claudeWorktreePath(repo.path, "").quoted()}".execOrThrow()

        assertEquals("eval-0123abcd-case_3_1\nmy-worktree", left)
    }
}
