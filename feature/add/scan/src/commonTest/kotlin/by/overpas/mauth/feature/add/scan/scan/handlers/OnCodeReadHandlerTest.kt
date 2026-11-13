package by.overpas.mauth.feature.add.scan.scan.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpAuthUriParser
import by.overpas.mauth.core.otp.OtpAuthUriResult
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.base32DecodeNoPadding
import by.overpas.mauth.feature.add.scan.ScanNotice
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Action
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Intent
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Label
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Message
import by.overpas.mauth.feature.add.scan.scan.ScanStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class OnCodeReadHandlerTest {

    private val stateFlow = MutableStateFlow(State())
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = StandardTestDispatcher(),
        )
    private val sut = OnCodeReadHandler(OtpAuthUriParser())
    private val accountText = "otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP&issuer=GitHub"
    private val account = OtpAuthUriResult.Account(
        name = "octocat",
        issuer = "GitHub",
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("JBSWY3DPEHPK3PXP".base32DecodeNoPadding()),
            period = 30.seconds,
        ),
    )

    @Test
    fun `account code is remembered and saving starts`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.CodeRead(accountText), Message.SavingStarted)

            sut.runWith(Intent.OnCodeRead(accountText))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `account code is forwarded to be saved`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Action.Save(account))

            sut.runWith(Intent.OnCodeRead(accountText))
            val actual = forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `other text shows the not an account notice`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(
                Message.CodeRead("hello"),
                Message.NoticeShown(ScanNotice.NotAnAccount),
            )

            sut.runWith(Intent.OnCodeRead("hello"))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `other text forwards nothing`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = emptyList<Action>()

            sut.runWith(Intent.OnCodeRead("hello"))
            val actual = forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `the same text read again is ignored`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(lastReadText = "hello", notice = ScanNotice.NotAnAccount)
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnCodeRead("hello"))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `another text after a notice is handled`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(lastReadText = "hello", notice = ScanNotice.NotAnAccount)
            val expected = listOf(
                Message.CodeRead("world"),
                Message.NoticeShown(ScanNotice.NotAnAccount),
            )

            sut.runWith(Intent.OnCodeRead("world"))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `a code is ignored while another one is saved`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(lastReadText = accountText, isSaving = true)
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnCodeRead("hello"))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
