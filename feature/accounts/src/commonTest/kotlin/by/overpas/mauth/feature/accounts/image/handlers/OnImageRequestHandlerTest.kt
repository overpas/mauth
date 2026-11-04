package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Action
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Intent
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Label
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Message
import by.overpas.mauth.feature.accounts.image.AccountImageStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnImageRequestHandlerTest {

    private val stateFlow = MutableStateFlow(State())
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = StandardTestDispatcher(),
        )
    private val sut = OnImageRequestHandler()

    @Test
    fun `picker is requested`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.PickerRequested)

            sut.runWith(Intent.OnImageRequest)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `picker is not requested while an image is read`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(isReading = true)
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnImageRequest)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `picker is not requested while the picker is open`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(isPickerOpen = true)
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnImageRequest)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
