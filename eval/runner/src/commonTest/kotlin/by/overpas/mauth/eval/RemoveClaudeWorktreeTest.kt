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
    fun `a removed worktree leaves only the branches from before`() {
        sut(repo.path, worktree, setOf("main"))
        val branches = repo.git(repo.path, "for-each-ref --format='%(refname:short)' refs/heads")

        assertEquals("main", branches)
    }

    @Test
    fun `a removed worktree is not listed`() {
        sut(repo.path, worktree, setOf("main"))
        val worktrees = repo.git(repo.path, "worktree list --porcelain").lines().count { it.startsWith("worktree ") }

        assertEquals(1, worktrees)
    }

    @Test
    fun `a removed worktree has no directory`() {
        sut(repo.path, worktree, setOf("main"))
        val status = "test -e ${worktree.quoted()}".exec().status

        assertEquals(1, status)
    }

    @Test
    fun `a branch from before the run is kept`() {
        sut(repo.path, worktree, setOf("main", "agent-branch"))
        val branches = repo.git(repo.path, "for-each-ref --format='%(refname:short)' refs/heads")

        assertEquals("agent-branch\nmain", branches)
    }
}
