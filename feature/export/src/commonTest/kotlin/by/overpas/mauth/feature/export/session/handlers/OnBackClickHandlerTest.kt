package by.overpas.mauth.feature.export.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.export.session.ExportSessionStore.Action
import by.overpas.mauth.feature.export.session.ExportSessionStore.Intent
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import by.overpas.mauth.feature.export.session.ExportSessionStore.Step
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnBackClickHandlerTest {

    private val stateFlow = MutableStateFlow(State(accountsPerCode = 10))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = StandardTestDispatcher(),
        )
    private val sut = OnBackClickHandler()

    @Test
    fun `back with the warning open closes the warning`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(accountsPerCode = 10, step = Step.Choose, isWarningShown = true)
            val expected = listOf(Message.WarningClosed)

            sut.runWith(Intent.OnBackClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `back with the warning open keeps the export open`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(accountsPerCode = 10, step = Step.Choose, isWarningShown = true)
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnBackClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `back from the account choice returns to the choice of the way`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(accountsPerCode = 10, step = Step.Choose)
            val expected = listOf(Message.StepChanged(Step.Pick))

            sut.runWith(Intent.OnBackClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `back from the codes clears the state`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(accountsPerCode = 10, step = Step.Codes)
            val expected = listOf(Message.Cleared)

            sut.runWith(Intent.OnBackClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `back from the codes closes the export`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(accountsPerCode = 10, step = Step.Codes)
            val expected = listOf(Label.Close)

            sut.runWith(Intent.OnBackClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `back from the choice of the way closes the export`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Label.Close)

            sut.runWith(Intent.OnBackClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
