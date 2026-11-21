package by.overpas.mauth.core.work

import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class JvmWorkSchedulerTest {

    private val lifecycle = LifecycleRegistry()

    @Test
    fun `start with a work on runs it once`() =
        runTest {
            val work = FakeBackgroundWork("work", isTurnedOn = true)
            val sut = JvmWorkScheduler(setOf(work))
            val expected = 1

            sut.start(lifecycle)
            val actual = work.runCount

            assertEquals(expected, actual)
        }

    @Test
    fun `start with a work off does not run it`() =
        runTest {
            val work = FakeBackgroundWork("work", isTurnedOn = false)
            val sut = JvmWorkScheduler(setOf(work))
            val expected = 0

            sut.start(lifecycle)
            val actual = work.runCount

            assertEquals(expected, actual)
        }
}
