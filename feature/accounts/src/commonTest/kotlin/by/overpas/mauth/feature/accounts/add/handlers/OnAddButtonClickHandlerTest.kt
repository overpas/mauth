package by.overpas.mauth.feature.accounts.add.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Intent
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Label
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Message
import by.overpas.mauth.feature.accounts.add.AccountAddStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnAddButtonClickHandlerTest {

    private val stateFlow = MutableStateFlow(State(isCameraAvailable = false))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = stateFlow,
            context = StandardTestDispatcher(),
        )
    private val sut = OnAddButtonClickHandler()

    @Test
    fun `menu opens when the camera is not supported`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.MenuOpened)

            sut.runWith(Intent.OnAddButtonClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `manual screen does not open`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnAddButtonClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `menu stays closed while an image is being read`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(isReading = true)
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnAddButtonClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
