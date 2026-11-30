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
    fun `the lock starts before the first start of the app`() =
        runTest {
            val appLockEvents = FakeAppLockEvents()
            val sut = DefaultAppLockRunner(appLockEvents, StandardTestDispatcher(testScheduler))
            val lifecycle = LifecycleRegistry()
            lifecycle.create()
            val expected = listOf("start", "app start")

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            lifecycle.start()
            val actual = appLockEvents.calls

            assertEquals(expected, actual)
        }

    @Test
    fun `a stop and a start of the app reach the lock`() =
        runTest {
            val appLockEvents = FakeAppLockEvents()
            val sut = DefaultAppLockRunner(appLockEvents, StandardTestDispatcher(testScheduler))
            val lifecycle = LifecycleRegistry()
            lifecycle.start()
            val expected = listOf("start", "app start", "app stop", "app start")

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            lifecycle.stop()
            lifecycle.start()
            val actual = appLockEvents.calls

            assertEquals(expected, actual)
        }

    @Test
    fun `a cancelled runner no longer reaches the lock`() =
        runTest {
            val appLockEvents = FakeAppLockEvents()
            val sut = DefaultAppLockRunner(appLockEvents, StandardTestDispatcher(testScheduler))
            val lifecycle = LifecycleRegistry()
            lifecycle.create()
            val expected = listOf("start")

            val job = backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            job.cancel()
            runCurrent()
            lifecycle.start()
            val actual = appLockEvents.calls

            assertEquals(expected, actual)
        }
}
