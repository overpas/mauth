package by.overpas.mauth.feature.lock.unlock.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.feature.lock.FakeAppLock
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Action
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Message
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveAppLockHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
        stateFlow = MutableStateFlow(State()),
        context = testDispatcher,
    )

    @Test
    fun `a locked app stops the checking and refreshes the screen`() =
        runTest(testDispatcher) {
            val sut = ObserveAppLockHandler(FakeAppLock(AppLockState.Locked))
            val expected = listOf(Message.CheckingChanged(isChecking = false)) to
                listOf(Action.CheckScreenLock)

            with(scope) { sut.runWith(Action.ObserveAppLock) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages to scope.forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `a checking app keeps the screen checking and refreshes nothing`() =
        runTest(testDispatcher) {
            val sut = ObserveAppLockHandler(FakeAppLock(AppLockState.Checking))
            val expected = listOf(Message.CheckingChanged(isChecking = true)) to
                emptyList<Action>()

            with(scope) { sut.runWith(Action.ObserveAppLock) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages to scope.forwardedActions

            assertEquals(expected, actual)
        }
}
