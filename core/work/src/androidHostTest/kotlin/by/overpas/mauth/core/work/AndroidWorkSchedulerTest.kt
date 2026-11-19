package by.overpas.mauth.core.work

import android.content.Context
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AndroidWorkSchedulerTest {

    private val context: Context = RuntimeEnvironment.getApplication()
    private val workManager: WorkManager
    private val owner = Owner()
    private val dispatcher = UnconfinedTestDispatcher()

    init {
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        workManager = WorkManager.getInstance(context)
    }

    @Test
    fun aWorkThatTurnsOnIsEnqueuedAsUniquePeriodicWorkWithANetworkConstraint() {
        val sut = AndroidWorkScheduler(
            workManager = workManager,
            works = setOf(FakeBackgroundWork("work", flowOf(false, true))),
            processLifecycle = owner.lifecycle,
            dispatcher = dispatcher,
        )
        val expected = true to NetworkType.CONNECTED

        sut.start()
        val info = workManager.getWorkInfosForUniqueWork("work").get().single()
        val actual = (info.periodicityInfo != null) to info.constraints.requiredNetworkType

        assertEquals(expected, actual)
    }

    @Test
    fun aWorkThatTurnsOnIsEnqueuedToRunOnceAtOnce() {
        val sut = AndroidWorkScheduler(
            workManager = workManager,
            works = setOf(FakeBackgroundWork("work", flowOf(false, true))),
            processLifecycle = owner.lifecycle,
            dispatcher = dispatcher,
        )
        val expected = 1

        sut.start()
        val actual = workManager.getWorkInfosForUniqueWork("work.now").get().size

        assertEquals(expected, actual)
    }

    @Test
    fun aWorkThatIsOnAtStartIsNotRunAtOnce() {
        val sut = AndroidWorkScheduler(
            workManager = workManager,
            works = setOf(FakeBackgroundWork("work", flowOf(true))),
            processLifecycle = owner.lifecycle,
            dispatcher = dispatcher,
        )
        val expected = 0

        sut.start()
        val actual = workManager.getWorkInfosForUniqueWork("work.now").get().size

        assertEquals(expected, actual)
    }

    @Test
    fun goingToTheBackgroundEnqueuesUniqueOneTimeWork() {
        val sut = AndroidWorkScheduler(
            workManager = workManager,
            works = setOf(FakeBackgroundWork("work", flowOf(true))),
            processLifecycle = owner.lifecycle,
            dispatcher = dispatcher,
        )
        val expected = 1

        sut.start()
        owner.handle(Lifecycle.Event.ON_START)
        owner.handle(Lifecycle.Event.ON_STOP)
        owner.handle(Lifecycle.Event.ON_START)
        owner.handle(Lifecycle.Event.ON_STOP)
        val actual = workManager.getWorkInfosForUniqueWork("work.background").get().size

        assertEquals(expected, actual)
    }

    @Test
    fun goingToTheBackgroundDoesNotEnqueueAWorkThatIsOff() {
        val sut = AndroidWorkScheduler(
            workManager = workManager,
            works = setOf(FakeBackgroundWork("work", flowOf(false))),
            processLifecycle = owner.lifecycle,
            dispatcher = dispatcher,
        )
        val expected = 0

        sut.start()
        owner.handle(Lifecycle.Event.ON_START)
        owner.handle(Lifecycle.Event.ON_STOP)
        val actual = workManager.getWorkInfosForUniqueWork("work.background").get().size

        assertEquals(expected, actual)
    }

    @Test
    fun aWorkThatTurnsOffIsCancelled() {
        val sut = AndroidWorkScheduler(
            workManager = workManager,
            works = setOf(FakeBackgroundWork("work", flowOf(true, false))),
            processLifecycle = owner.lifecycle,
            dispatcher = dispatcher,
        )
        val expected = WorkInfo.State.CANCELLED

        sut.start()
        val actual = workManager.getWorkInfosForUniqueWork("work").get().single().state

        assertEquals(expected, actual)
    }

    private class Owner : LifecycleOwner {

        override val lifecycle: Lifecycle
            field = LifecycleRegistry.createUnsafe(this)

        fun handle(event: Lifecycle.Event) {
            lifecycle.handleLifecycleEvent(event)
        }
    }
}
