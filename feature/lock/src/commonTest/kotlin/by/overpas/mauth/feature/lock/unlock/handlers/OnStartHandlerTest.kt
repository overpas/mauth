package by.overpas.mauth.feature.lock.unlock.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Action
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Intent
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Message
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnStartHandlerTest {

    private val sut = OnStartHandler()

    @Test
    fun `a start refreshes the screen when the lock is checked`() {
        val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
            stateFlow = MutableStateFlow(State(isChecking = false)),
            context = StandardTestDispatcher(),
        )
        val expected = listOf(Action.CheckScreenLock)

        with(scope) { sut.runWith(Intent.OnStart) }
        val actual = scope.forwardedActions

        assertEquals(expected, actual)
    }

    @Test
    fun `a start refreshes nothing while the lock is checking`() {
        val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
            stateFlow = MutableStateFlow(State(isChecking = true)),
            context = StandardTestDispatcher(),
        )
        val expected = emptyList<Action>()

        with(scope) { sut.runWith(Intent.OnStart) }
        val actual = scope.forwardedActions

        assertEquals(expected, actual)
    }
}
