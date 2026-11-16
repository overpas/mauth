package by.overpas.mauth.feature.export.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.migration.TransferCodeText
import by.overpas.mauth.feature.export.session.ExportCode
import by.overpas.mauth.feature.export.session.ExportSessionStore.Action
import by.overpas.mauth.feature.export.session.ExportSessionStore.Intent
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnPreviousClickHandlerTest {

    private val stateFlow = MutableStateFlow(
        State(
            codes = listOf(
                ExportCode(TransferCodeText("one"), 1),
                ExportCode(TransferCodeText("two"), 1),
            ),
            codeIndex = 1,
        ),
    )
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = StandardTestDispatcher(),
        )
    private val sut = OnPreviousClickHandler()

    @Test
    fun `previous code is shown`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.CodeMoved(0))

            sut.runWith(Intent.OnPreviousClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `first code stays`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(
                codes = listOf(ExportCode(TransferCodeText("one"), 1)),
                codeIndex = 0,
            )
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnPreviousClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
