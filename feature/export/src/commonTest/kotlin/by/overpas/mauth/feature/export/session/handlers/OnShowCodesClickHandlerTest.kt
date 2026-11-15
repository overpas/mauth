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

class OnShowCodesClickHandlerTest {

    private val stateFlow = MutableStateFlow(State(accountsPerCode = 10, tickedIds = setOf("a")))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = StandardTestDispatcher(),
        )
    private val sut = OnShowCodesClickHandler()

    @Test
    fun `warning opens when an account is ticked`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.WarningOpened)

            sut.runWith(Intent.OnShowCodesClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `warning stays closed when no account is ticked`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(accountsPerCode = 10, tickedIds = emptySet())
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnShowCodesClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
