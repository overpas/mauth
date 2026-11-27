package by.overpas.mauth.feature.lock.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.lock.FakeAppLock
import by.overpas.mauth.feature.lock.FakeScreenLock
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Intent
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Label
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Message
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class OnResumeHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
        stateFlow = MutableStateFlow(State()),
        context = testDispatcher,
    )

    @Test
    fun `the stored flag and the screen lock are loaded`() =
        runTest(testDispatcher) {
            val sut = OnResumeHandler(
                appLock = FakeAppLock(isEnabled = true),
                screenLock = FakeScreenLock(isScreenLockSet = true),
            )
            val expected = listOf(Message.StatusLoaded(isEnabled = true, hasScreenLock = true))

            with(scope) { sut.runWith(Intent.OnResume) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `a device with no screen lock is loaded as such`() =
        runTest(testDispatcher) {
            val sut = OnResumeHandler(
                appLock = FakeAppLock(isEnabled = false),
                screenLock = FakeScreenLock(isScreenLockSet = false),
            )
            val expected = listOf(Message.StatusLoaded(isEnabled = false, hasScreenLock = false))

            with(scope) { sut.runWith(Intent.OnResume) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `a read that ends after a change of the flag keeps the changed flag`() =
        runTest(testDispatcher) {
            val stateFlow = MutableStateFlow(State(isEnabled = false))
            val changingScope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
                stateFlow = stateFlow,
                context = testDispatcher,
            )
            val sut = OnResumeHandler(
                appLock = FakeAppLock(isEnabled = false),
                screenLock = FakeScreenLock(isScreenLockSet = true),
            )
            val expected = listOf(Message.StatusLoaded(isEnabled = true, hasScreenLock = true))

            with(changingScope) { sut.runWith(Intent.OnResume) }
            stateFlow.value = State(isEnabled = true)
            testScheduler.advanceUntilIdle()
            val actual = changingScope.dispatchedMessages

            assertEquals(expected, actual)
        }
}
