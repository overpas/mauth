package by.overpas.mauth.core.lock.confirmation.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.DeviceAuthResult
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Intent
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Label
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Message
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnPromptResultHandlerTest {

    private val scope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
        stateFlow = MutableStateFlow(State(requestKey = "export", isPromptRequested = true)),
        context = StandardTestDispatcher(),
    )
    private val sut = OnPromptResultHandler()

    @Test
    fun `a confirmed prompt confirms the kept key`() =
        with(scope) {
            val expected = listOf(Label.Confirmed("export"))

            sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Confirmed))
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `a cancelled prompt confirms nothing`() =
        with(scope) {
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Cancelled))
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `a failed prompt confirms nothing`() =
        with(scope) {
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Failed))
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `every result clears the request`() =
        with(scope) {
            val expected = listOf(Message.RequestCleared)

            sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Failed))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
