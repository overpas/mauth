package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.FakePickedImage
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Action
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Intent
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Label
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Message
import by.overpas.mauth.feature.accounts.image.AccountImageStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnImagePickedHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(isPickerRequested = true)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnImagePickedHandler()

    @Test
    fun `closed picker only answers the request`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.PickerAnswered)

            sut.runWith(Intent.OnImagePicked(image = null))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `closed picker starts no work`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = emptyList<Action>()

            sut.runWith(Intent.OnImagePicked(image = null))
            val actual = forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `picked image starts the reading`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.PickerAnswered, Message.ReadingStarted(1))

            sut.runWith(Intent.OnImagePicked(image = FakePickedImage()))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `picked image is read and its reading is shown later`() =
        with(testSafeCoroutineExecutorScope) {
            val image = FakePickedImage()
            val expected = listOf(Action.ShowReading(1), Action.Read(image))

            sut.runWith(Intent.OnImagePicked(image = image))
            val actual = forwardedActions

            assertEquals(expected, actual)
        }
}
