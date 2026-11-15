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

class OnTickClickHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(accountsPerCode = 10)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnTickClickHandler()

    @Test
    fun `tick is toggled`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.TickToggled("a"))

            sut.runWith(Intent.OnTickClick("a"))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
