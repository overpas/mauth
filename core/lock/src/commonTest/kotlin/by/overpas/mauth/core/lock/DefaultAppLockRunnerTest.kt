package by.overpas.mauth.core.lock

import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import com.arkivanov.essenty.lifecycle.start
import com.arkivanov.essenty.lifecycle.stop
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class DefaultAppLockRunnerTest {

    @Test
    fun `a stop and a start of the app reach the lock`() =
        runTest {
            val appLockLifecycleCallbacks = FakeAppLockLifecycleCallbacks()
            val sut = DefaultAppLockRunner(
                appLockLifecycleCallbacks,
                StandardTestDispatcher(testScheduler),
            )
            val lifecycle = LifecycleRegistry()
            lifecycle.start()
            val expected = listOf("app launch", "app start", "app stop", "app start")

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            lifecycle.stop()
            lifecycle.start()
            val actual = appLockLifecycleCallbacks.calls

            assertEquals(expected, actual)
        }

    @Test
    fun `a cancelled runner no longer reaches the lock`() =
        runTest {
            val appLockLifecycleCallbacks = FakeAppLockLifecycleCallbacks()
            val sut = DefaultAppLockRunner(
                appLockLifecycleCallbacks,
                StandardTestDispatcher(testScheduler),
            )
            val lifecycle = LifecycleRegistry()
            lifecycle.create()
            val expected = listOf("app launch")

            val job = backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            job.cancel()
            runCurrent()
            lifecycle.start()
            val actual = appLockLifecycleCallbacks.calls

            assertEquals(expected, actual)
        }
}
