package by.overpas.mauth.feature.lock.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.prompt.DeviceAuthResult
import by.overpas.mauth.feature.lock.FakeAppLock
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
            val appLock = FakeAppLock(isEnabled = false)
            val sut = OnPromptResultHandler(appLock)
            val scope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
                stateFlow = MutableStateFlow(State(isEnabled = false, isPromptRequested = true)),
                context = testDispatcher,
            )
            val expected = Triple(
                first = true,
                second = listOf(true),
                third = listOf(Message.PromptAnswered, Message.EnabledChanged(true)),
            )

            with(scope) { sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Confirmed)) }
            testScheduler.advanceUntilIdle()
            val actual = Triple(
                first = appLock.isEnabled,
                second = appLock.enabledChanges.toList(),
                third = scope.dispatchedMessages,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `a confirmed prompt turns the lock off when it is on`() =
        runTest(testDispatcher) {
            val appLock = FakeAppLock(isEnabled = true)
            val sut = OnPromptResultHandler(appLock)
            val scope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
                stateFlow = MutableStateFlow(State(isEnabled = true, isPromptRequested = true)),
                context = testDispatcher,
            )
            val expected = Triple(
                first = false,
                second = listOf(false),
                third = listOf(Message.PromptAnswered, Message.EnabledChanged(false)),
            )

            with(scope) { sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Confirmed)) }
            testScheduler.advanceUntilIdle()
            val actual = Triple(
                first = appLock.isEnabled,
                second = appLock.enabledChanges.toList(),
                third = scope.dispatchedMessages,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `a cancelled prompt changes nothing`() =
        runTest(testDispatcher) {
            val appLock = FakeAppLock(isEnabled = false)
            val sut = OnPromptResultHandler(appLock)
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
                first = appLock.enabledChanges.size,
                second = appLock.enabledChanges.toList(),
                third = scope.dispatchedMessages,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `a failed prompt changes nothing`() =
        runTest(testDispatcher) {
            val appLock = FakeAppLock(isEnabled = false)
            val sut = OnPromptResultHandler(appLock)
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
                first = appLock.enabledChanges.size,
                second = appLock.enabledChanges.toList(),
                third = scope.dispatchedMessages,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `a flag that cannot be written keeps the lock as it was`() =
        runTest(testDispatcher) {
            val failure = IllegalStateException("failed")
            val appLock = FakeAppLock(isEnabled = false, writeFailure = failure)
            val sut = OnPromptResultHandler(appLock)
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
