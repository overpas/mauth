package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.migration.GoogleMigrationAccount
import by.overpas.mauth.feature.add.importing.FakeIdGenerator
import by.overpas.mauth.feature.add.importing.FakeOtpDb
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import by.overpas.mauth.feature.add.importing.session.ReviewAccount
import by.overpas.mauth.feature.add.importing.session.ReviewData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class OnImportClickHandlerTest {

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
    private val bob = alice.copy(name = "bob", issuer = "Beta")
    private val review = ReviewData(
        fresh = listOf(
            ReviewAccount(key = 0, account = alice),
            ReviewAccount(key = 1, account = bob),
        ),
        skipped = emptyList(),
        unsupported = emptyList(),
    )
    private val testDispatcher = StandardTestDispatcher()
    private val otpDb = FakeOtpDb()
    private val sut = OnImportClickHandler(otpDb = otpDb, idGenerator = FakeIdGenerator("new_id"))
    private val tickedScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(review = review, tickedKeys = setOf(1))),
            context = testDispatcher,
        )
    private val unTickedScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(review = review, tickedKeys = emptySet())),
            context = testDispatcher,
        )
    private val busyScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(
                State(review = review, tickedKeys = setOf(0), isImporting = true),
            ),
            context = testDispatcher,
        )

    @Test
    fun `ticked accounts are stored at once`() =
        with(tickedScope) {
            val expected = listOf(
                OtpInfo(id = "new_id-1", name = "bob", issuer = "Beta", config = bob.config),
            )

            sut.runWith(Intent.OnImportClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.otpInfos

            assertEquals(expected, actual)
        }

    @Test
    fun `import starts`() =
        with(tickedScope) {
            val expected = listOf(Message.ImportStarted)

            sut.runWith(Intent.OnImportClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `count of the stored accounts is published`() =
        with(tickedScope) {
            val expected = listOf(Label.Imported(count = 1))

            sut.runWith(Intent.OnImportClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `failure to store is reported and nothing is published`() =
        with(tickedScope) {
            otpDb.rejectInserts()
            val expected = listOf(Message.ImportStarted, Message.ImportFailed)

            sut.runWith(Intent.OnImportClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `nothing is stored without a tick`() =
        with(unTickedScope) {
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnImportClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `nothing is stored while another import runs`() =
        with(busyScope) {
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnImportClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
