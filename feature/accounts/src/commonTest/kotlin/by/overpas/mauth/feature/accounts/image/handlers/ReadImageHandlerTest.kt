package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.qrimage.QrImageReadResult
import by.overpas.mauth.feature.accounts.FakePickedImage
import by.overpas.mauth.feature.accounts.FakeQrImageReader
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Action
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Label
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Message
import by.overpas.mauth.feature.accounts.image.AccountImageStore.State
import by.overpas.mauth.feature.accounts.image.ImageProblem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class ReadImageHandlerTest {

    private val qrImageReader = FakeQrImageReader()
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(isReading = true)),
            context = testDispatcher,
        )
    private val sut = ReadImageHandler(qrImageReader = qrImageReader)

    @Test
    fun `read texts are forwarded to find the account`() =
        with(testSafeCoroutineExecutorScope) {
            qrImageReader.result = QrImageReadResult.Codes(
                listOf("https://example.com", "otpauth://totp/a"),
            )
            val expected = listOf(
                Action.FindAccount(listOf("https://example.com", "otpauth://totp/a")),
            )

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `read texts dispatch no message`() =
        with(testSafeCoroutineExecutorScope) {
            qrImageReader.result = QrImageReadResult.Codes(listOf("https://example.com"))
            val expected = emptyList<Message>()

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `the picked image is the one that is read`() =
        with(testSafeCoroutineExecutorScope) {
            val image = FakePickedImage()
            val expected = listOf(image)

            sut.runWith(Action.Read(image))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = qrImageReader.readImages

            assertEquals(expected, actual)
        }

    @Test
    fun `image with no code shows the no code problem`() =
        with(testSafeCoroutineExecutorScope) {
            qrImageReader.result = QrImageReadResult.NoCode
            val expected = listOf(Message.ReadingFailed(ImageProblem.NoCode))

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `file that cannot be read shows the unreadable problem`() =
        with(testSafeCoroutineExecutorScope) {
            qrImageReader.result = QrImageReadResult.Unreadable
            val expected = listOf(Message.ReadingFailed(ImageProblem.Unreadable))

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `image with no code forwards nothing`() =
        with(testSafeCoroutineExecutorScope) {
            qrImageReader.result = QrImageReadResult.NoCode
            val expected = emptyList<Action>()

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = forwardedActions

            assertEquals(expected, actual)
        }
}
