package by.overpas.mauth.feature.export.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.export.session.ExportSessionStore.Action
import by.overpas.mauth.feature.export.session.ExportSessionStore.Intent
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import by.overpas.mauth.feature.export.session.ExportSessionStore.Way
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnSingleCodesClickHandlerTest {

    private val stateFlow = MutableStateFlow(State())
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = StandardTestDispatcher(),
        )
    private val sut = OnSingleCodesClickHandler()

    @Test
    fun `account choice opens`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.WayChosen(Way.SingleCodes))

            sut.runWith(Intent.OnSingleCodesClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
