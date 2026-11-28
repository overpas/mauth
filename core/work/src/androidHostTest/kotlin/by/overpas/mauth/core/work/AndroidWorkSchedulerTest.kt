package by.overpas.mauth.core.work

import android.content.Context
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.resume
import com.arkivanov.essenty.lifecycle.stop
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AndroidWorkSchedulerTest {

    private val context: Context = RuntimeEnvironment.getApplication()
    private val workManager: WorkManager
        get() = WorkManager.getInstance(context)
    private val lifecycle = LifecycleRegistry()

    @BeforeTest
    fun setUp() {
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
    }

    @Test
    fun aWorkThatIsOnAtStartIsEnqueuedAsUniquePeriodicWorkWithANetworkConstraint() =
        runTest {
            val sut = AndroidWorkScheduler(
                mainDispatcher = StandardTestDispatcher(testScheduler),
                androidWorkEnqueuer = AndroidWorkEnqueuer(workManager),
                backgroundWorks = setOf(FakeBackgroundWork("work", isTurnedOn = true)),
                workRequestServer = WorkRequestServer(emptySet()),
            )
            val expected = true to NetworkType.CONNECTED

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            val info = workManager.getWorkInfosForUniqueWork("work").get().single()
            val actual = (info.periodicityInfo != null) to info.constraints.requiredNetworkType

            assertEquals(expected, actual)
        }

    @Test
    fun aWorkThatIsOffAtStartIsNotEnqueued() =
        runTest {
            val sut = AndroidWorkScheduler(
                mainDispatcher = StandardTestDispatcher(testScheduler),
                androidWorkEnqueuer = AndroidWorkEnqueuer(workManager),
                backgroundWorks = setOf(FakeBackgroundWork("work", isTurnedOn = false)),
                workRequestServer = WorkRequestServer(emptySet()),
            )
            val expected = 0

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            val actual = workManager.getWorkInfosForUniqueWork("work").get().size

            assertEquals(expected, actual)
        }

    @Test
    fun goingToTheBackgroundEnqueuesUniqueOneTimeWork() =
        runTest {
            val sut = AndroidWorkScheduler(
                mainDispatcher = StandardTestDispatcher(testScheduler),
                androidWorkEnqueuer = AndroidWorkEnqueuer(workManager),
                backgroundWorks = setOf(FakeBackgroundWork("work", isTurnedOn = true)),
                workRequestServer = WorkRequestServer(emptySet()),
            )
            val expected = 1

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            lifecycle.resume()
            lifecycle.stop()
            runCurrent()
            lifecycle.resume()
            lifecycle.stop()
            runCurrent()
            val actual = workManager.getWorkInfosForUniqueWork("work.background").get().size

            assertEquals(expected, actual)
        }

    @Test
    fun goingToTheBackgroundDoesNotEnqueueAWorkThatIsOff() =
        runTest {
            val sut = AndroidWorkScheduler(
                mainDispatcher = StandardTestDispatcher(testScheduler),
                androidWorkEnqueuer = AndroidWorkEnqueuer(workManager),
                backgroundWorks = setOf(FakeBackgroundWork("work", isTurnedOn = false)),
                workRequestServer = WorkRequestServer(emptySet()),
            )
            val expected = 0

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            lifecycle.resume()
            lifecycle.stop()
            runCurrent()
            val actual = workManager.getWorkInfosForUniqueWork("work.background").get().size

            assertEquals(expected, actual)
        }

    @Test
    fun aSecondStopReplacesTheBackgroundRunThatDidNotEnd() =
        runTest {
            val sut = AndroidWorkScheduler(
                mainDispatcher = StandardTestDispatcher(testScheduler),
                androidWorkEnqueuer = AndroidWorkEnqueuer(workManager),
                backgroundWorks = setOf(FakeBackgroundWork("work", isTurnedOn = true)),
                workRequestServer = WorkRequestServer(emptySet()),
            )
            val expected = false to 1

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            lifecycle.resume()
            lifecycle.stop()
            runCurrent()
            val firstId = workManager.getWorkInfosForUniqueWork("work.background").get().single().id
            lifecycle.resume()
            lifecycle.stop()
            runCurrent()
            val infos = workManager.getWorkInfosForUniqueWork("work.background").get()
            val actual = infos.any { it.id == firstId } to infos.size

            assertEquals(expected, actual)
        }

    @Test
    fun schedulePeriodicEnqueuesUniquePeriodicWork() =
        runTest {
            val sut = AndroidWorkScheduler(
                mainDispatcher = StandardTestDispatcher(testScheduler),
                androidWorkEnqueuer = AndroidWorkEnqueuer(workManager),
                backgroundWorks = emptySet(),
                workRequestServer = WorkRequestServer(emptySet()),
            )
            val expected = WorkInfo.State.ENQUEUED

            sut.schedulePeriodic("work")
            val actual = workManager.getWorkInfosForUniqueWork("work").get().single().state

            assertEquals(expected, actual)
        }

    @Test
    fun cancelCancelsThePeriodicWork() =
        runTest {
            val sut = AndroidWorkScheduler(
                mainDispatcher = StandardTestDispatcher(testScheduler),
                androidWorkEnqueuer = AndroidWorkEnqueuer(workManager),
                backgroundWorks = emptySet(),
                workRequestServer = WorkRequestServer(emptySet()),
            )
            sut.schedulePeriodic("work")
            val expected = WorkInfo.State.CANCELLED

            sut.cancel("work")
            val actual = workManager.getWorkInfosForUniqueWork("work").get().single().state

            assertEquals(expected, actual)
        }
}
