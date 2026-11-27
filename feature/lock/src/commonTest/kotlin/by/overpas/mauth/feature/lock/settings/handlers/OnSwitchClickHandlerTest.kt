package by.overpas.mauth.feature.lock.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Intent
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Label
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Message
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnSwitchClickHandlerTest {

    private val sut = OnSwitchClickHandler()

    @Test
    fun `a click asks the prompt when the device has a screen lock`() {
        val scope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State(hasScreenLock = true)),
            context = StandardTestDispatcher(),
        )
        val expected = listOf(Message.PromptRequested)

        with(scope) { sut.runWith(Intent.OnSwitchClick) }
        val actual = scope.dispatchedMessages

        assertEquals(expected, actual)
    }

    @Test
    fun `a click does nothing when the device has no screen lock`() {
        val scope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State(hasScreenLock = false)),
            context = StandardTestDispatcher(),
        )
        val expected = emptyList<Message>()

        with(scope) { sut.runWith(Intent.OnSwitchClick) }
        val actual = scope.dispatchedMessages

        assertEquals(expected, actual)
    }
}
