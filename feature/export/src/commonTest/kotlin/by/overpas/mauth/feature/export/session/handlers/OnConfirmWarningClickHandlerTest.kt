package by.overpas.mauth.feature.export.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.migration.GoogleMigrationAccount
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
import by.overpas.mauth.core.otp.migration.GoogleMigrationParser
import by.overpas.mauth.core.otp.migration.GoogleMigrationResult
import by.overpas.mauth.feature.export.session.ExportAccount
import by.overpas.mauth.feature.export.session.ExportSessionStore.Action
import by.overpas.mauth.feature.export.session.ExportSessionStore.Intent
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class OnConfirmWarningClickHandlerTest {

    private val accounts = List(12) { index ->
        ExportAccount(
            id = "id-$index",
            issuer = "Alpha",
            name = "user$index",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = Secret("secret-$index".encodeToByteArray()),
                period = 30.seconds,
            ),
            isExportable = true,
        )
    }
    private val stateFlow = MutableStateFlow(
        State(
            accountsPerCode = 10,
            accounts = accounts,
            tickedIds = accounts.map(ExportAccount::id).toSet(),
        ),
    )
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = StandardTestDispatcher(),
        )
    private val parser = GoogleMigrationParser()
    private val sut = OnConfirmWarningClickHandler(GoogleMigrationEncoder(batchIdSource = { 9 }))

    @Test
    fun `codes hold at most ten accounts`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(10, 2)

            sut.runWith(Intent.OnConfirmWarningClick)
            val built = dispatchedMessages.filterIsInstance<Message.CodesBuilt>().single()
            val actual = built.codes.map { code -> code.accountCount }

            assertEquals(expected, actual)
        }

    @Test
    fun `codes carry the ticked accounts`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = accounts.map { account ->
                GoogleMigrationAccount.Supported(
                    name = account.name,
                    issuer = account.issuer,
                    config = account.config,
                )
            }

            sut.runWith(Intent.OnConfirmWarningClick)
            val built = dispatchedMessages.filterIsInstance<Message.CodesBuilt>().single()
            val actual = built.codes.flatMap { code ->
                (parser.parse(code.text) as GoogleMigrationResult.Batch).accounts
            }

            assertEquals(expected, actual)
        }

    @Test
    fun `unticked accounts stay out of the codes`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(
                accountsPerCode = 10,
                accounts = accounts,
                tickedIds = setOf("id-3"),
            )
            val expected = listOf(1)

            sut.runWith(Intent.OnConfirmWarningClick)
            val built = dispatchedMessages.filterIsInstance<Message.CodesBuilt>().single()
            val actual = built.codes.map { code -> code.accountCount }

            assertEquals(expected, actual)
        }

    @Test
    fun `codes open`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Label.OpenCodes)

            sut.runWith(Intent.OnConfirmWarningClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `nothing is built without a tick`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(
                accountsPerCode = 10,
                accounts = accounts,
                tickedIds = emptySet(),
            )
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnConfirmWarningClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
