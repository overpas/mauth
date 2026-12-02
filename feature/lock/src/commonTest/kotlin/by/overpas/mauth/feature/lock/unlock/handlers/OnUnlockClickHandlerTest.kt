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

class OnUnlockClickHandlerTest {

    private val sut = OnUnlockClickHandler()

    @Test
    fun `a click requests the prompt`() {
        val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
            stateFlow = MutableStateFlow(State(isChecking = false, isPromptRequested = false)),
            context = StandardTestDispatcher(),
        )
        val expected = listOf(Message.PromptRequested)

        with(scope) { sut.runWith(Intent.OnUnlockClick) }
        val actual = scope.dispatchedMessages

        assertEquals(expected, actual)
    }

    @Test
    fun `a click requests no second prompt while one shows`() {
        val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
            stateFlow = MutableStateFlow(State(isChecking = false, isPromptRequested = true)),
            context = StandardTestDispatcher(),
        )
        val expected = emptyList<Message>()

        with(scope) { sut.runWith(Intent.OnUnlockClick) }
        val actual = scope.dispatchedMessages

        assertEquals(expected, actual)
    }
}
