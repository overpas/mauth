package by.overpas.mauth.core.lock

import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.pause
import com.arkivanov.essenty.lifecycle.resume
import com.arkivanov.essenty.lifecycle.start
import com.arkivanov.essenty.lifecycle.stop
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

internal class DefaultAppLockTest {

    private val start = Instant.fromEpochSeconds(1_800_000_000L)

    @Test
    fun `the state is checking until the flag is read`() =
        runTest {
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(),
                currentTime = { start },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val expected = AppLockState.Checking

            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `the state is unlocked at once on a platform with no lock`() =
        runTest {
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(isSupported = false),
                currentTime = { start },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val expected = AppLockState.Unlocked

            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `the lock is locked at start when the flag is on`() =
        runTest {
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(),
                currentTime = { start },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val lifecycle = LifecycleRegistry()
            lifecycle.resume()
            val expected = AppLockState.Locked

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `the lock is locked at start when the flag cannot be read`() =
        runTest {
            val failure = IllegalStateException("failed")
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.failure(failure)),
                screenLock = FakeScreenLock(),
                currentTime = { start },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val lifecycle = LifecycleRegistry()
            lifecycle.resume()
            val expected = AppLockState.Locked

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `the lock is unlocked at start when the flag is off`() =
        runTest {
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(false)),
                screenLock = FakeScreenLock(),
                currentTime = { start },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val lifecycle = LifecycleRegistry()
            lifecycle.resume()
            val expected = AppLockState.Unlocked

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `the lock is unlocked on a platform with no lock`() =
        runTest {
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(isSupported = false),
                currentTime = { start },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val lifecycle = LifecycleRegistry()
            lifecycle.resume()
            val expected = AppLockState.Unlocked

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `unlock opens the lock`() =
        runTest {
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(),
                currentTime = { start },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val lifecycle = LifecycleRegistry()
            lifecycle.resume()
            val expected = AppLockState.Unlocked

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            sut.unlock()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `a return after 29 seconds keeps the lock open`() =
        runTest {
            val now = MutableStateFlow(start)
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(),
                currentTime = { now.value },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val lifecycle = LifecycleRegistry()
            lifecycle.resume()
            val expected = AppLockState.Unlocked

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            sut.unlock()
            lifecycle.pause()
            lifecycle.stop()
            now.value = start + 29.seconds
            lifecycle.start()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `a return after 30 seconds locks`() =
        runTest {
            val now = MutableStateFlow(start)
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(),
                currentTime = { now.value },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val lifecycle = LifecycleRegistry()
            lifecycle.resume()
            val expected = AppLockState.Locked

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            sut.unlock()
            lifecycle.pause()
            lifecycle.stop()
            now.value = start + 30.seconds
            lifecycle.start()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `a clock that went back locks`() =
        runTest {
            val now = MutableStateFlow(start)
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(),
                currentTime = { now.value },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val lifecycle = LifecycleRegistry()
            lifecycle.resume()
            val expected = AppLockState.Locked

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            sut.unlock()
            lifecycle.pause()
            lifecycle.stop()
            now.value = start - 1.seconds
            lifecycle.start()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `a return after a long time does not lock when the lock is turned off`() =
        runTest {
            val now = MutableStateFlow(start)
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(),
                currentTime = { now.value },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val lifecycle = LifecycleRegistry()
            lifecycle.resume()
            val expected = AppLockState.Unlocked

            backgroundScope.launch { sut.runWith(lifecycle) }
            runCurrent()
            sut.unlock()
            sut.setEnabled(isEnabled = false)
            lifecycle.pause()
            lifecycle.stop()
            now.value = start + 1.seconds * 600
            lifecycle.start()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `the lock is on when the flag cannot be read`() =
        runTest {
            val failure = IllegalStateException("failed")
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.failure(failure)),
                screenLock = FakeScreenLock(),
                currentTime = { start },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )

            val isOn = sut.isOn()

            assertTrue(isOn)
        }

    @Test
    fun `the lock is off on a platform with no lock`() =
        runTest {
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(isSupported = false),
                currentTime = { start },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )

            val isOn = sut.isOn()

            assertFalse(isOn)
        }

    @Test
    fun `a stored flag that is off turns the lock off`() =
        runTest {
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(false)),
                screenLock = FakeScreenLock(),
                currentTime = { start },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )

            val isOn = sut.isOn()

            assertFalse(isOn)
        }

    @Test
    fun `a flag that is set is stored`() =
        runTest {
            val lockSettings = FakeLockSettings(Result.success(false))
            val sut = DefaultAppLock(
                lockSettings = lockSettings,
                screenLock = FakeScreenLock(),
                currentTime = { start },
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val expected = Result.success(true)

            sut.setEnabled(isEnabled = true)
            val actual = lockSettings.enabled

            assertEquals(expected, actual)
        }
}
