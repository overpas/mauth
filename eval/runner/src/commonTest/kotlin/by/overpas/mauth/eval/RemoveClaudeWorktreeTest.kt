package by.overpas.mauth.eval

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class RemoveClaudeWorktreeTest {

    private val repo = TempGitRepo()

    private val worktree = claudeWorktreePath(repo.path, "eval-x")

    private val sut = ::removeClaudeWorktree

    init {
        repo.git(repo.path, "worktree add -q -b worktree-eval-x ${worktree.quoted()}")
        repo.git(repo.path, "worktree lock ${worktree.quoted()}")
        repo.git(worktree, "checkout -q -b agent-branch")
    }

    @AfterTest
    fun tearDown() {
        repo.delete()
    }

    @Test
    fun `a removed worktree returns its branches`() {
        val expected = setOf("worktree-eval-x", "agent-branch")

        val branches = sut(repo.path, worktree)

        assertEquals(expected, branches)
    }

    @Test
    fun `a removed worktree keeps its branches`() {
        sut(repo.path, worktree)
        val branches = repo.git(repo.path, "for-each-ref --format='%(refname:short)' refs/heads")

        assertEquals("agent-branch\nmain\nworktree-eval-x", branches)
    }

    @Test
    fun `a removed worktree is not listed`() {
        sut(repo.path, worktree)
        val worktrees = repo.git(
            repo.path,
            "worktree list --porcelain",
        ).lines().count { it.startsWith("worktree ") }

        assertEquals(1, worktrees)
    }

    @Test
    fun `a removed worktree has no directory`() {
        sut(repo.path, worktree)
        val status = "test -e ${worktree.quoted()}".exec().status

        assertEquals(1, status)
    }
}
