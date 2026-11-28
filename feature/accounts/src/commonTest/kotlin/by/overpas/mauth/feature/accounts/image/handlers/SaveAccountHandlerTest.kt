package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpAuthUriResult
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.base32DecodeNoPadding
import by.overpas.mauth.feature.accounts.FakeIdGenerator
import by.overpas.mauth.feature.accounts.FakeOtpDb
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

class SaveAccountHandlerTest {

    private val otpDb = FakeOtpDb()
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(isReading = true)),
            context = testDispatcher,
        )
    private val sut = SaveAccountHandler(
        otpDb = otpDb,
        idGenerator = FakeIdGenerator("new_id"),
    )
    private val githubConfig = TotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA1,
        digits = 6,
        secret = Secret("JBSWY3DPEHPK3PXP".base32DecodeNoPadding()),
        period = 30.seconds,
    )
    private val githubAccount = OtpAuthUriResult.Account(
        name = "octocat",
        issuer = "GitHub",
        config = githubConfig,
    )

    @Test
    fun `account is saved with a generated id`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(
                OtpInfo(id = "new_id", name = "octocat", issuer = "GitHub", config = githubConfig),
            )

            sut.runWith(Action.Save(githubAccount))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.currentEntries

            assertEquals(expected, actual)
        }

    @Test
    fun `saved account is published with its id`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Label.AccountAdded("new_id"))

            sut.runWith(Action.Save(githubAccount))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `saved account ends the reading`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.ReadingFinished)

            sut.runWith(Action.Save(githubAccount))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `known secret shows the duplicate problem with the issuer`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.replaceAll(
                listOf(
                    OtpInfo(id = "old_id", name = "other", issuer = "Other", config = githubConfig),
                ),
            )
            val expected = listOf(
                Message.ReadingFailed(ImageProblem.Duplicate(issuer = "GitHub", name = "octocat")),
            )

            sut.runWith(Action.Save(githubAccount))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `known secret shows the duplicate problem without an issuer`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.replaceAll(
                listOf(
                    OtpInfo(id = "old_id", name = "other", issuer = "Other", config = githubConfig),
                ),
            )
            val expected = listOf(
                Message.ReadingFailed(ImageProblem.Duplicate(issuer = null, name = "octocat")),
            )

            sut.runWith(Action.Save(githubAccount.copy(issuer = null)))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `known secret is not saved again`() =
        with(testSafeCoroutineExecutorScope) {
            val old = OtpInfo(
                id = "old_id",
                name = "other",
                issuer = "Other",
                config = githubConfig,
            )
            otpDb.replaceAll(listOf(old))
            val expected = listOf(old)

            sut.runWith(Action.Save(githubAccount))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.currentEntries

            assertEquals(expected, actual)
        }

    @Test
    fun `known secret publishes no label`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.replaceAll(
                listOf(
                    OtpInfo(id = "old_id", name = "other", issuer = "Other", config = githubConfig),
                ),
            )
            val expected = emptyList<Label>()

            sut.runWith(Action.Save(githubAccount))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
