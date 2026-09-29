package by.overpas.mauth.eval

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DeleteNewBranchesTest {

    private val repo = TempGitRepo()

    private val sut = ::deleteNewBranches

    init {
        repo.git(repo.path, "branch worktree-eval-x")
        repo.git(repo.path, "branch agent-branch")
    }

    @AfterTest
    fun tearDown() {
        repo.delete()
    }

    @Test
    fun `new branches are deleted`() {
        sut(repo.path, setOf("worktree-eval-x", "agent-branch"), setOf("main"))
        val branches = repo.git(repo.path, "for-each-ref --format='%(refname:short)' refs/heads")

        assertEquals("main", branches)
    }

    @Test
    fun `a branch from before the run is kept`() {
        sut(repo.path, setOf("worktree-eval-x", "agent-branch"), setOf("main", "agent-branch"))
        val branches = repo.git(repo.path, "for-each-ref --format='%(refname:short)' refs/heads")

        assertEquals("agent-branch\nmain", branches)
    }
}
