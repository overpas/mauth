package by.overpas.mauth.eval

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ClaudeWorktreePathTest {

    private val repo = TempGitRepo()

    private val linkedWorktree = "${repo.path}/.claude/worktrees/session"

    private val sut = ::claudeWorktreePath

    init {
        repo.git(repo.path, "worktree add -q -b session ${linkedWorktree.quoted()}")
    }

    @AfterTest
    fun tearDown() {
        repo.delete()
    }

    @Test
    fun `a linked worktree project resolves to the main checkout worktrees directory`() {
        val topLevel = repo.git(repo.path, "rev-parse --show-toplevel")
        val expected = "$topLevel/.claude/worktrees/eval-x"

        val actual = sut(linkedWorktree, "eval-x")

        assertEquals(expected, actual)
    }
}
