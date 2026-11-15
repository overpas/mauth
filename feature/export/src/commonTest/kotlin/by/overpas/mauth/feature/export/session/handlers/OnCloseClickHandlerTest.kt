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

class OnCloseClickHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(accountsPerCode = 10, tickedIds = setOf("a"))),
            context = StandardTestDispatcher(),
        )
    private val sut = OnCloseClickHandler()

    @Test
    fun `state is cleared`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.Cleared)

            sut.runWith(Intent.OnCloseClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `export closes`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Label.Close)

            sut.runWith(Intent.OnCloseClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
