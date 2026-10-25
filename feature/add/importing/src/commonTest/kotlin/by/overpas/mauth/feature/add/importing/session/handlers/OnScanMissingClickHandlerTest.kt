package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnScanMissingClickHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(isMissingCodesShown = true)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnScanMissingClickHandler()

    @Test
    fun `missing codes sheet hides`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.MissingCodesHidden)

            sut.runWith(Intent.OnScanMissingClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
