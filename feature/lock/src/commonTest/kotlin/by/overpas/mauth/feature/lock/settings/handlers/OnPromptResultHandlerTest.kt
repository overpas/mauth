package by.overpas.mauth.feature.lock.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.DeviceAuthResult
import by.overpas.mauth.feature.lock.FakeAppLock
import by.overpas.mauth.feature.lock.FakeLockSettings
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Intent
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Label
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Message
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class OnPromptResultHandlerTest {

    private val testDispatcher = StandardTestDispatcher()

    @Test
    fun `a confirmed prompt turns the lock on when it is off`() =
        runTest(testDispatcher) {
            val lockSettings = FakeLockSettings(Result.success(false))
            val appLock = FakeAppLock()
            val sut = OnPromptResultHandler(lockSettings, appLock)
            val scope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
                stateFlow = MutableStateFlow(State(isEnabled = false, isPromptRequested = true)),
                context = testDispatcher,
            )
            val expected = Triple(
                first = Result.success(true),
                second = listOf(true),
                third = listOf(Message.PromptAnswered, Message.EnabledChanged(true)),
            )

            with(scope) { sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Confirmed)) }
            testScheduler.advanceUntilIdle()
            val actual = Triple(
                first = lockSettings.enabled,
                second = appLock.enabledChanges.toList(),
                third = scope.dispatchedMessages,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `a confirmed prompt turns the lock off when it is on`() =
        runTest(testDispatcher) {
            val lockSettings = FakeLockSettings(Result.success(true))
            val appLock = FakeAppLock()
            val sut = OnPromptResultHandler(lockSettings, appLock)
            val scope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
                stateFlow = MutableStateFlow(State(isEnabled = true, isPromptRequested = true)),
                context = testDispatcher,
            )
            val expected = Triple(
                first = Result.success(false),
                second = listOf(false),
                third = listOf(Message.PromptAnswered, Message.EnabledChanged(false)),
            )

            with(scope) { sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Confirmed)) }
            testScheduler.advanceUntilIdle()
            val actual = Triple(
                first = lockSettings.enabled,
                second = appLock.enabledChanges.toList(),
                third = scope.dispatchedMessages,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `a cancelled prompt changes nothing`() =
        runTest(testDispatcher) {
            val lockSettings = FakeLockSettings(Result.success(false))
            val appLock = FakeAppLock()
            val sut = OnPromptResultHandler(lockSettings, appLock)
            val scope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
                stateFlow = MutableStateFlow(State(isEnabled = false, isPromptRequested = true)),
                context = testDispatcher,
            )
            val expected = Triple(
                first = 0,
                second = emptyList<Boolean>(),
                third = listOf(Message.PromptAnswered),
            )

            with(scope) { sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Cancelled)) }
            testScheduler.advanceUntilIdle()
            val actual = Triple(
                first = lockSettings.writeCount,
                second = appLock.enabledChanges.toList(),
                third = scope.dispatchedMessages,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `a failed prompt changes nothing`() =
        runTest(testDispatcher) {
            val lockSettings = FakeLockSettings(Result.success(false))
            val appLock = FakeAppLock()
            val sut = OnPromptResultHandler(lockSettings, appLock)
            val scope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
                stateFlow = MutableStateFlow(State(isEnabled = false, isPromptRequested = true)),
                context = testDispatcher,
            )
            val expected = Triple(
                first = 0,
                second = emptyList<Boolean>(),
                third = listOf(Message.PromptAnswered),
            )

            with(scope) { sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Failed)) }
            testScheduler.advanceUntilIdle()
            val actual = Triple(
                first = lockSettings.writeCount,
                second = appLock.enabledChanges.toList(),
                third = scope.dispatchedMessages,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `a flag that cannot be written keeps the lock as it was`() =
        runTest(testDispatcher) {
            val failure = IllegalStateException("failed")
            val lockSettings = FakeLockSettings(Result.success(false), writeFailure = failure)
            val appLock = FakeAppLock()
            val sut = OnPromptResultHandler(lockSettings, appLock)
            val scope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
                stateFlow = MutableStateFlow(State(isEnabled = false, isPromptRequested = true)),
                context = testDispatcher,
            )
            val expected = emptyList<Boolean>() to listOf(Message.PromptAnswered)

            with(scope) { sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Confirmed)) }
            testScheduler.advanceUntilIdle()
            val actual = appLock.enabledChanges.toList() to scope.dispatchedMessages

            assertEquals(expected, actual)
        }
}
