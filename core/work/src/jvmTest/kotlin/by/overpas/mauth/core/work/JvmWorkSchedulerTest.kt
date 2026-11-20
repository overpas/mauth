package by.overpas.mauth.core.work

import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class JvmWorkSchedulerTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @Test
    fun `start with a work on runs it once`() =
        runTest(dispatcher) {
            val work = FakeBackgroundWork("work", isTurnedOn = true)
            val sut = JvmWorkScheduler(setOf(work), dispatcher)
            val expected = 1

            sut.start()
            val actual = work.runCount

            assertEquals(expected, actual)
        }

    @Test
    fun `start with a work off does not run it`() =
        runTest(dispatcher) {
            val work = FakeBackgroundWork("work", isTurnedOn = false)
            val sut = JvmWorkScheduler(setOf(work), dispatcher)
            val expected = 0

            sut.start()
            val actual = work.runCount

            assertEquals(expected, actual)
        }
}
