package by.overpas.mauth.feature.lock.unlock.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.lock.FakeScreenLock
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Action
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Message
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class CheckScreenLockHandlerTest {

    @Test
    fun `a screen lock requests the prompt`() {
        val sut = CheckScreenLockHandler(FakeScreenLock(isScreenLockSet = true))
        val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
            stateFlow = MutableStateFlow(State(isChecking = false)),
            context = StandardTestDispatcher(),
        )
        val expected = listOf(
            Message.ScreenLockChanged(hasScreenLock = true),
            Message.PromptRequested,
        )

        with(scope) { sut.runWith(Action.CheckScreenLock) }
        val actual = scope.dispatchedMessages

        assertEquals(expected, actual)
    }

    @Test
    fun `no screen lock requests no prompt`() {
        val sut = CheckScreenLockHandler(FakeScreenLock(isScreenLockSet = false))
        val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
            stateFlow = MutableStateFlow(State(isChecking = false)),
            context = StandardTestDispatcher(),
        )
        val expected = listOf(Message.ScreenLockChanged(hasScreenLock = false))

        with(scope) { sut.runWith(Action.CheckScreenLock) }
        val actual = scope.dispatchedMessages

        assertEquals(expected, actual)
    }

    @Test
    fun `a prompt that shows is not requested again`() {
        val sut = CheckScreenLockHandler(FakeScreenLock(isScreenLockSet = true))
        val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
            stateFlow = MutableStateFlow(State(isChecking = false, isPromptRequested = true)),
            context = StandardTestDispatcher(),
        )
        val expected = listOf(Message.ScreenLockChanged(hasScreenLock = true))

        with(scope) { sut.runWith(Action.CheckScreenLock) }
        val actual = scope.dispatchedMessages

        assertEquals(expected, actual)
    }
}
