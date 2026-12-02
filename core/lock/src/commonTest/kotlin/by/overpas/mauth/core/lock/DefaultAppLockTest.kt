package by.overpas.mauth.core.lock

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

internal class DefaultAppLockTest {

    @Test
    fun `the state is checking until the flag is read`() =
        runTest {
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(),
                bootTime = TestTimeSource(),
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
                bootTime = TestTimeSource(),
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
                bootTime = TestTimeSource(),
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val expected = AppLockState.Locked

            sut.onAppLaunch()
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
                bootTime = TestTimeSource(),
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val expected = AppLockState.Locked

            sut.onAppLaunch()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `the lock is unlocked at start when the flag is off`() =
        runTest {
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(false)),
                screenLock = FakeScreenLock(),
                bootTime = TestTimeSource(),
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val expected = AppLockState.Unlocked

            sut.onAppLaunch()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `the lock is unlocked on a platform with no lock`() =
        runTest {
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(isSupported = false),
                bootTime = TestTimeSource(),
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val expected = AppLockState.Unlocked

            sut.onAppLaunch()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `unlock opens the lock`() =
        runTest {
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(),
                bootTime = TestTimeSource(),
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val expected = AppLockState.Unlocked

            sut.onAppLaunch()
            sut.unlock()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `a return after 29 seconds keeps the lock open`() =
        runTest {
            val bootTime = TestTimeSource()
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(),
                bootTime = bootTime,
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val expected = AppLockState.Unlocked

            sut.onAppLaunch()
            sut.unlock()
            sut.onAppStop()
            bootTime += 29.seconds
            sut.onAppStart()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `a return after 30 seconds locks`() =
        runTest {
            val bootTime = TestTimeSource()
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(),
                bootTime = bootTime,
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val expected = AppLockState.Locked

            sut.onAppLaunch()
            sut.unlock()
            sut.onAppStop()
            bootTime += 30.seconds
            sut.onAppStart()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `a return after five minutes of boot time locks`() =
        runTest {
            val bootTime = TestTimeSource()
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(),
                bootTime = bootTime,
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val expected = AppLockState.Locked

            sut.onAppLaunch()
            sut.unlock()
            sut.onAppStop()
            bootTime += 5.minutes
            sut.onAppStart()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `a return after a long time does not lock when the lock is turned off`() =
        runTest {
            val bootTime = TestTimeSource()
            val sut = DefaultAppLock(
                lockSettings = FakeLockSettings(Result.success(true)),
                screenLock = FakeScreenLock(),
                bootTime = bootTime,
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val expected = AppLockState.Unlocked

            sut.onAppLaunch()
            sut.unlock()
            sut.setOn(isOn = false)
            sut.onAppStop()
            bootTime += 10.minutes
            sut.onAppStart()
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
                bootTime = TestTimeSource(),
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
                bootTime = TestTimeSource(),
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
                bootTime = TestTimeSource(),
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
                bootTime = TestTimeSource(),
                mainDispatcher = StandardTestDispatcher(testScheduler),
            )
            val expected = Result.success(true)

            sut.setOn(isOn = true)
            val actual = lockSettings.storedValue

            assertEquals(expected, actual)
        }
}
