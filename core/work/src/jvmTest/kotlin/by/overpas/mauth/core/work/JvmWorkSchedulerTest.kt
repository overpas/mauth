package by.overpas.mauth.core.work

import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class JvmWorkSchedulerTest {

    private val lifecycle = LifecycleRegistry()

    @Test
    fun `start with a work on runs it once`() =
        runTest {
            val work = FakeBackgroundWork("work", isTurnedOn = true)
            val works = setOf<BackgroundWork>(work)
            val sut = JvmWorkScheduler(
                backgroundWorks = works,
                workRequestServer = WorkRequestServer(works),
            )
            val expected = 1

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            val actual = work.runCount

            assertEquals(expected, actual)
        }

    @Test
    fun `start with a work off does not run it`() =
        runTest {
            val work = FakeBackgroundWork("work", isTurnedOn = false)
            val works = setOf<BackgroundWork>(work)
            val sut = JvmWorkScheduler(
                backgroundWorks = works,
                workRequestServer = WorkRequestServer(works),
            )
            val expected = 0

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            val actual = work.runCount

            assertEquals(expected, actual)
        }

    @Test
    fun `a work run now goes on when its caller is cancelled`() =
        runTest {
            val gate = CompletableDeferred<Unit>()
            val work = FakeBackgroundWork(id = "work", isTurnedOn = false, gate = gate)
            val works = setOf<BackgroundWork>(work)
            val sut = JvmWorkScheduler(
                backgroundWorks = works,
                workRequestServer = WorkRequestServer(works),
            )
            val expected = 1

            backgroundScope.launch { sut.runWith(lifecycle) }
            val caller = launch { sut.runNow("work") }
            runCurrent()
            caller.cancel()
            gate.complete(Unit)
            runCurrent()
            val actual = work.runCount

            assertEquals(expected, actual)
        }
}
