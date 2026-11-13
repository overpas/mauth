package by.overpas.mauth.feature.add.scan.scan.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpAuthUriResult
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.base32DecodeNoPadding
import by.overpas.mauth.feature.add.scan.FakeIdGenerator
import by.overpas.mauth.feature.add.scan.FakeOtpDb
import by.overpas.mauth.feature.add.scan.ScanNotice
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Action
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Label
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Message
import by.overpas.mauth.feature.add.scan.scan.ScanStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class SaveAccountHandlerTest {

    private val otpDb = FakeOtpDb()
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(isSaving = true)),
            context = testDispatcher,
        )
    private val sut = SaveAccountHandler(otpDb = otpDb, idGenerator = FakeIdGenerator("new_id"))
    private val secret = Secret("JBSWY3DPEHPK3PXP".base32DecodeNoPadding())
    private val totpConfig = TotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA256,
        digits = 8,
        secret = secret,
        period = 60.seconds,
    )
    private val account = OtpAuthUriResult.Account(
        name = "octocat",
        issuer = "GitHub",
        config = totpConfig,
    )

    @Test
    fun `account is inserted with a generated id`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(
                OtpInfo(id = "new_id", name = "octocat", issuer = "GitHub", config = totpConfig),
            )

            sut.runWith(Action.Save(account))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.otpInfos

            assertEquals(expected, actual)
        }

    @Test
    fun `counter based account is inserted with its counter`() =
        with(testSafeCoroutineExecutorScope) {
            val hotpConfig = HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                counter = 7L,
            )
            val expected = hotpConfig

            sut.runWith(
                Action.Save(
                    OtpAuthUriResult.Account(name = "ana", issuer = null, config = hotpConfig),
                ),
            )
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.otpInfos.single().config

            assertEquals(expected, actual)
        }

    @Test
    fun `added account is published with its id`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Label.AccountAdded("new_id"))

            sut.runWith(Action.Save(account))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `account with a known secret shows the duplicate notice`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.add(OtpInfo(id = "old_id", name = "other", issuer = "Other", config = totpConfig))
            val expected = listOf(
                Message.NoticeShown(ScanNotice.Duplicate(issuer = "GitHub", name = "octocat")),
            )

            sut.runWith(Action.Save(account))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `duplicate notice has no issuer when the code has none`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.add(OtpInfo(id = "old_id", name = "other", issuer = "Other", config = totpConfig))
            val expected = listOf(
                Message.NoticeShown(ScanNotice.Duplicate(issuer = null, name = "octocat")),
            )

            sut.runWith(
                Action.Save(
                    OtpAuthUriResult.Account(name = "octocat", issuer = null, config = totpConfig),
                ),
            )
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `duplicate account is not inserted`() =
        with(testSafeCoroutineExecutorScope) {
            val old = OtpInfo(id = "old_id", name = "other", issuer = "Other", config = totpConfig)
            otpDb.add(old)
            val expected = listOf(old)

            sut.runWith(Action.Save(account))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.otpInfos

            assertEquals(expected, actual)
        }

    @Test
    fun `duplicate account publishes no label`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.add(OtpInfo(id = "old_id", name = "other", issuer = "Other", config = totpConfig))
            val expected = emptyList<Label>()

            sut.runWith(Action.Save(account))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `insert failure dispatches SaveFailed`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.rejectInserts()
            val expected = listOf(Message.SaveFailed)

            sut.runWith(Action.Save(account))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `insert failure publishes no label`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.rejectInserts()
            val expected = emptyList<Label>()

            sut.runWith(Action.Save(account))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
