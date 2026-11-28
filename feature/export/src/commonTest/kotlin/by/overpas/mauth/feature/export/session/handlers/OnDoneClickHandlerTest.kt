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

class OnDoneClickHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(tickedIds = setOf("a"))),
            context = StandardTestDispatcher(),
        )
    private val sut = OnDoneClickHandler()

    @Test
    fun `export closes`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Label.Close)

            sut.runWith(Intent.OnDoneClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
