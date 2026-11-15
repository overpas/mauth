package by.overpas.mauth.feature.export.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.export.session.ExportSessionStore.Action
import by.overpas.mauth.feature.export.session.ExportSessionStore.Intent
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnCancelWarningClickHandlerTest {

    private val stateFlow = MutableStateFlow(State(accountsPerCode = 10, isWarningShown = true))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = StandardTestDispatcher(),
        )
    private val sut = OnCancelWarningClickHandler()

    @Test
    fun `warning closes`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.WarningClosed)

            sut.runWith(Intent.OnCancelWarningClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
