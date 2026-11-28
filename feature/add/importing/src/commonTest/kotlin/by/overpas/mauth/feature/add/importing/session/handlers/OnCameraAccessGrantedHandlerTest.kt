package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Step
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnCameraAccessGrantedHandlerTest {

    private val stateFlow = MutableStateFlow(State(step = Step.GoogleSteps))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = StandardTestDispatcher(),
        )
    private val sut = OnCameraAccessGrantedHandler()

    @Test
    fun `scanner opens from the steps`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.StepChanged(Step.TransferScanner))

            sut.runWith(Intent.OnCameraAccessGranted)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `late access keeps the review`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(step = Step.Review)
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnCameraAccessGranted)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
