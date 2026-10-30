package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpAuthUriParser
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.base32DecodeNoPadding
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
import kotlin.time.Duration.Companion.seconds

class ReadImageHandlerTest {

    private val qrImageReader = FakeQrImageReader()
    private val otpDb = FakeOtpDb()
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(isReading = true)),
            context = testDispatcher,
        )
    private val sut = ReadImageHandler(
        qrImageReader = qrImageReader,
        parser = OtpAuthUriParser(),
        otpDb = otpDb,
        idGenerator = FakeIdGenerator("new_id"),
    )
    private val githubText = "otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP&issuer=GitHub"
    private val githubConfig = TotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA1,
        digits = 6,
        secret = Secret("JBSWY3DPEHPK3PXP".base32DecodeNoPadding()),
        period = 30.seconds,
    )

    @Test
    fun `first account code is saved with a generated id`() =
        with(testSafeCoroutineExecutorScope) {
            qrImageReader.result = QrImageReadResult.Codes(
                listOf(
                    "https://example.com",
                    githubText,
                    "otpauth://totp/Other:ana?secret=GEZDGNBVGY3TQOJQ&issuer=Other",
                ),
            )
            val expected = listOf(OtpInfo(id = "new_id", name = "octocat", issuer = "GitHub", config = githubConfig))

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.currentEntries

            assertEquals(expected, actual)
        }

    @Test
    fun `saved account is published with its id`() =
        with(testSafeCoroutineExecutorScope) {
            qrImageReader.result = QrImageReadResult.Codes(listOf(githubText))
            val expected = listOf(Label.AccountAdded("new_id"))

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `saved account ends the reading`() =
        with(testSafeCoroutineExecutorScope) {
            qrImageReader.result = QrImageReadResult.Codes(listOf(githubText))
            val expected = listOf(Message.ReadingFinished)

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
    fun `codes that are not accounts show the not an account problem`() =
        with(testSafeCoroutineExecutorScope) {
            qrImageReader.result = QrImageReadResult.Codes(
                listOf("https://example.com", "otpauth-migration://offline?data=abc"),
            )
            val expected = listOf(Message.ReadingFailed(ImageProblem.NotAnAccount))

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `codes that are not accounts save nothing`() =
        with(testSafeCoroutineExecutorScope) {
            qrImageReader.result = QrImageReadResult.Codes(listOf("https://example.com"))
            val expected = emptyList<OtpInfo>()

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.currentEntries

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
    fun `known secret shows the duplicate problem with the issuer`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.replaceAll(listOf(OtpInfo(id = "old_id", name = "other", issuer = "Other", config = githubConfig)))
            qrImageReader.result = QrImageReadResult.Codes(listOf(githubText))
            val expected = listOf(Message.ReadingFailed(ImageProblem.Duplicate(issuer = "GitHub", name = "octocat")))

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `known secret shows the duplicate problem without an issuer`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.replaceAll(listOf(OtpInfo(id = "old_id", name = "other", issuer = "Other", config = githubConfig)))
            qrImageReader.result = QrImageReadResult.Codes(
                listOf("otpauth://totp/octocat?secret=JBSWY3DPEHPK3PXP"),
            )
            val expected = listOf(Message.ReadingFailed(ImageProblem.Duplicate(issuer = null, name = "octocat")))

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `known secret is not saved again`() =
        with(testSafeCoroutineExecutorScope) {
            val old = OtpInfo(id = "old_id", name = "other", issuer = "Other", config = githubConfig)
            otpDb.replaceAll(listOf(old))
            qrImageReader.result = QrImageReadResult.Codes(listOf(githubText))
            val expected = listOf(old)

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.currentEntries

            assertEquals(expected, actual)
        }

    @Test
    fun `known secret publishes no label`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.replaceAll(listOf(OtpInfo(id = "old_id", name = "other", issuer = "Other", config = githubConfig)))
            qrImageReader.result = QrImageReadResult.Codes(listOf(githubText))
            val expected = emptyList<Label>()

            sut.runWith(Action.Read(FakePickedImage()))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
