package by.overpas.mauth.feature.export.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
import by.overpas.mauth.feature.export.FakeOtpDb
import by.overpas.mauth.feature.export.session.ExportAccount
import by.overpas.mauth.feature.export.session.ExportSessionStore.Action
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class LoadAccountsHandlerTest {

    private val thirtySecondConfig = TotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA1,
        digits = 6,
        secret = Secret("AAAAAAAAAA".encodeToByteArray()),
        period = 30.seconds,
    )
    private val minuteConfig = thirtySecondConfig.copy(
        secret = Secret("BBBBBBBBBB".encodeToByteArray()),
        period = 60.seconds,
    )
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(accountsPerCode = 10)),
            context = testDispatcher,
        )
    private val otpDb = FakeOtpDb(
        listOf(
            OtpInfo(id = "a", name = "alice", issuer = "Alpha", config = thirtySecondConfig),
            OtpInfo(id = "b", name = "bob", issuer = "Beta", config = minuteConfig),
        ),
    )
    private val sut = LoadAccountsHandler(
        otpDb = otpDb,
        encoder = GoogleMigrationEncoder(batchIdSource = { 1 }),
    )

    @Test
    fun `accounts are loaded with their exportability`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(
                Message.AccountsLoaded(
                    listOf(
                        ExportAccount(
                            id = "a",
                            issuer = "Alpha",
                            name = "alice",
                            config = thirtySecondConfig,
                            isExportable = true,
                        ),
                        ExportAccount(
                            id = "b",
                            issuer = "Beta",
                            name = "bob",
                            config = minuteConfig,
                            isExportable = false,
                        ),
                    ),
                ),
            )

            sut.runWith(Action.Load)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
