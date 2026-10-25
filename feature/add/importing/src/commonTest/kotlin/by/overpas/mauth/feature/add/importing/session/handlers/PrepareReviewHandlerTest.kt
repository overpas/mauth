package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.GoogleMigrationAccount
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.feature.add.importing.FakeOtpDb
import by.overpas.mauth.feature.add.importing.ImportNotice
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import by.overpas.mauth.feature.add.importing.session.ReviewAccount
import by.overpas.mauth.feature.add.importing.session.ReviewBuilder
import by.overpas.mauth.feature.add.importing.session.ReviewData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class PrepareReviewHandlerTest {

    private val alice = GoogleMigrationAccount.Supported(
        name = "alice",
        issuer = "Alpha",
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("AAAAAAAAAA".encodeToByteArray()),
            period = 30.seconds,
        ),
    )
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(batches = mapOf(0 to listOf(alice)))),
            context = testDispatcher,
        )
    private val otpDb = FakeOtpDb()
    private val sut = PrepareReviewHandler(ReviewBuilder(otpDb))

    @Test
    fun `review is prepared from the read codes`() =
        with(testSafeCoroutineExecutorScope) {
            val review = ReviewData(
                fresh = listOf(ReviewAccount(key = 0, account = alice)),
                skipped = emptyList(),
                unsupported = emptyList(),
            )
            val expected = listOf(Message.ReviewPrepared(review))

            sut.runWith(Action.PrepareReview)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `review opens`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Label.OpenReview)

            sut.runWith(Action.PrepareReview)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `notice is shown when the review cannot be built`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.rejectLookups()
            val expected = listOf(Message.NoticeShown(ImportNotice.ReviewFailed))

            sut.runWith(Action.PrepareReview)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `review does not open when it cannot be built`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.rejectLookups()
            val expected = emptyList<Label>()

            sut.runWith(Action.PrepareReview)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
