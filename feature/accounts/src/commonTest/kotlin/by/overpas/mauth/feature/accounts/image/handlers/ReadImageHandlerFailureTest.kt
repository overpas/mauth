package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.OtpAuthUriParser
import by.overpas.mauth.core.qrimage.QrImageReadResult
import by.overpas.mauth.feature.accounts.FakeIdGenerator
import by.overpas.mauth.feature.accounts.FakeOtpDb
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

class ReadImageHandlerFailureTest {

    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(isReading = true)),
            context = testDispatcher,
        )
    private val sut = ReadImageHandler(
        qrImageReader = FakeQrImageReader(
            QrImageReadResult.Codes(listOf("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP")),
        ),
        parser = OtpAuthUriParser(),
        otpDb = FakeOtpDb(isInsertFailing = true),
        idGenerator = FakeIdGenerator("new_id"),
    )

    @Test
    fun `failed save shows the save failed problem`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.ReadingFailed(ImageProblem.SaveFailed))

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `failed save publishes no label`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = emptyList<Label>()

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
