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

class OnTickAllClickHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State()),
            context = StandardTestDispatcher(),
        )
    private val sut = OnTickAllClickHandler()

    @Test
    fun `all ticks toggle`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.AllTickToggled)

            sut.runWith(Intent.OnTickAllClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
