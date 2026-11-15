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

class OnBackClickHandlerTest {

    private val pickScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(step = Step.Pick)),
            context = StandardTestDispatcher(),
        )
    private val stepsScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(step = Step.GoogleSteps)),
            context = StandardTestDispatcher(),
        )
    private val scannerScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(step = Step.TransferScanner)),
            context = StandardTestDispatcher(),
        )
    private val reviewScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(step = Step.Review)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnBackClickHandler()

    @Test
    fun `back from the app choice clears the session`() =
        with(pickScope) {
            val expected = listOf(Message.Cleared)

            sut.runWith(Intent.OnBackClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `back from the app choice closes the import`() =
        with(pickScope) {
            val expected = listOf(Label.Close)

            sut.runWith(Intent.OnBackClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `back from the steps opens the app choice`() =
        with(stepsScope) {
            val expected = listOf(Message.StepChanged(Step.Pick))

            sut.runWith(Intent.OnBackClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `back from the scanner stops the scanning`() =
        with(scannerScope) {
            val expected = listOf(Action.StopScanning)

            sut.runWith(Intent.OnBackClick)
            val actual = forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `back from the review opens the steps`() =
        with(reviewScope) {
            val expected = listOf(Message.StepChanged(Step.GoogleSteps))

            sut.runWith(Intent.OnBackClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
