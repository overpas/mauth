package by.overpas.mauth.feature.export.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpAuthUriEncoder
import by.overpas.mauth.core.otp.OtpAuthUriParser
import by.overpas.mauth.core.otp.OtpAuthUriResult
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.migration.GoogleMigrationAccount
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
import by.overpas.mauth.core.otp.migration.GoogleMigrationParser
import by.overpas.mauth.core.otp.migration.GoogleMigrationResult
import by.overpas.mauth.feature.export.session.ExportAccount
import by.overpas.mauth.feature.export.session.ExportCode
import by.overpas.mauth.feature.export.session.ExportSessionStore.Action
import by.overpas.mauth.feature.export.session.ExportSessionStore.Intent
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import by.overpas.mauth.feature.export.session.ExportSessionStore.Way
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
            isTransferExportable = true,
        )
    }
    private val stateFlow = MutableStateFlow(
        State(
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
    private val sut = OnConfirmWarningClickHandler(
        migrationEncoder = GoogleMigrationEncoder(batchIdSource = { 9 }),
        uriEncoder = OtpAuthUriEncoder(),
    )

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
                (parser.parse(code.text.value) as GoogleMigrationResult.Batch).accounts
            }

            assertEquals(expected, actual)
        }

    @Test
    fun `unticked accounts stay out of the codes`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(
                accounts = accounts,
                tickedIds = setOf("id-3"),
            )
            val expected = listOf(1)

            sut.runWith(Intent.OnConfirmWarningClick)
            val built = dispatchedMessages.filterIsInstance<Message.CodesBuilt>().single()
            val actual = built.codes.filterIsInstance<ExportCode.Transfer>().map { code ->
                code.accountCount
            }

            assertEquals(expected, actual)
        }

    @Test
    fun `nothing is built without a tick`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(
                accounts = accounts,
                tickedIds = emptySet(),
            )
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnConfirmWarningClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `single codes hold one ticked account each in row order`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(
                accounts = accounts,
                tickedIds = setOf("id-4", "id-1", "id-7"),
                way = Way.SingleCodes,
            )
            val expected = listOf(accounts[1], accounts[4], accounts[7])

            sut.runWith(Intent.OnConfirmWarningClick)
            val built = dispatchedMessages.filterIsInstance<Message.CodesBuilt>().single()
            val actual = built.codes.filterIsInstance<ExportCode.Single>().map { code ->
                code.account
            }

            assertEquals(expected, actual)
        }

    @Test
    fun `single codes hold the key uri of the account`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(
                accounts = accounts,
                tickedIds = setOf("id-2"),
                way = Way.SingleCodes,
            )
            val expected = OtpAuthUriResult.Account(
                name = "user2",
                issuer = "Alpha",
                config = accounts[2].config,
            )

            sut.runWith(Intent.OnConfirmWarningClick)
            val built = dispatchedMessages.filterIsInstance<Message.CodesBuilt>().single()
            val actual = OtpAuthUriParser().parse(built.codes.single().text.value)

            assertEquals(expected, actual)
        }
}
