package by.overpas.mauth.eval

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ForkPointTest {

    private val repo = TempGitRepo()

    private val develop = repo.git(repo.path, "rev-parse HEAD")

    private val sut = ::forkPoint

    @AfterTest
    fun tearDown() {
        repo.delete()
    }

    @Test
    fun `a branch from the base forks at the base`() {
        val base = repo.commit(dir = repo.path, message = "base")
        repo.commit(dir = repo.path, message = "agent")

        val forkPoint = sut(repo.path, base)

        assertEquals(base, forkPoint)
    }

    @Test
    fun `a branch from an older commit forks at that commit`() {
        repo.git(repo.path, "checkout -q -b feature")
        val base = repo.commit(dir = repo.path, message = "base")
        repo.git(repo.path, "checkout -q -b agent $develop")
        repo.commit(dir = repo.path, message = "agent")

        val forkPoint = sut(repo.path, base)

        assertEquals(develop, forkPoint)
    }
}
