package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.migration.GoogleMigrationAccount
import by.overpas.mauth.core.otp.migration.GoogleMigrationParser
import by.overpas.mauth.core.otp.migration.GoogleMigrationResult
import by.overpas.mauth.feature.add.importing.ImportNotice
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class OnCodeReadHandlerTest {

    private val firstOfTwoText = "otpauth-migration://offline?data=" +
        "CiAKCkFBQUFBQUFBQUESBWFsaWNlGgVBbHBoYSABKAEwAgodCgpCQkJCQkJCQkJCEgNib2IaBEJldGEgASgBMAIQ" +
        "ARgCKIkG"
    private val secondOfTwoText = "otpauth-migration://offline?data=" +
        "CiAKCkNDQ0NDQ0NDQ0MSBWNhcm9sGgVHYW1tYSABKAEwAhABGAIgASiJBg%3D%3D"
    private val otherExportText = "otpauth-migration://offline?data=" +
        "CiAKCkNDQ0NDQ0NDQ0MSBWNhcm9sGgVHYW1tYSABKAEwAhABGAIo%2BAY%3D"
    private val badIndexText = "otpauth-migration://offline?data=" +
        "CiAKCkFBQUFBQUFBQUESBWFsaWNlGgVBbHBoYSABKAEwAhABGAIgAiitBA%3D%3D"
    private val emptyBatchText = "otpauth-migration://offline?data=EAEYAiiuBA%3D%3D"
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
    private val bob = GoogleMigrationAccount.Supported(
        name = "bob",
        issuer = "Beta",
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("BBBBBBBBBB".encodeToByteArray()),
            period = 30.seconds,
        ),
    )
    private val carol = GoogleMigrationAccount.Supported(
        name = "carol",
        issuer = "Gamma",
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("CCCCCCCCCC".encodeToByteArray()),
            period = 30.seconds,
        ),
    )
    private val firstOfTwo = GoogleMigrationResult.Batch(
        id = 777,
        index = 0,
        size = 2,
        accounts = listOf(alice, bob),
    )
    private val secondOfTwo = GoogleMigrationResult.Batch(
        id = 777,
        index = 1,
        size = 2,
        accounts = listOf(carol),
    )
    private val sut = OnCodeReadHandler(GoogleMigrationParser())
    private val emptyScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State()),
            context = StandardTestDispatcher(),
        )
    private val firstReadScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(
                State(batchId = 777, batchSize = 2, batches = mapOf(0 to firstOfTwo.accounts)),
            ),
            context = StandardTestDispatcher(),
        )
    private val secondReadScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(
                State(batchId = 777, batchSize = 2, batches = mapOf(1 to secondOfTwo.accounts)),
            ),
            context = StandardTestDispatcher(),
        )
    private val firstReadAfterSecondScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(
                State(
                    batchId = 777,
                    batchSize = 2,
                    batches = mapOf(0 to firstOfTwo.accounts),
                    lastReadText = secondOfTwoText,
                ),
            ),
            context = StandardTestDispatcher(),
        )
    private val sameTextScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(lastReadText = firstOfTwoText)),
            context = StandardTestDispatcher(),
        )
    private val reviewFailedScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(
                State(
                    batchId = 777,
                    batchSize = 2,
                    batches = mapOf(0 to firstOfTwo.accounts, 1 to secondOfTwo.accounts),
                    notice = ImportNotice.ReviewFailed,
                ),
            ),
            context = StandardTestDispatcher(),
        )
    private val sheetShownScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(isMissingCodesShown = true)),
            context = StandardTestDispatcher(),
        )

    @Test
    fun `first code of two is kept with a notice`() =
        with(emptyScope) {
            val expected = listOf(
                Message.CodeRead(firstOfTwoText),
                Message.BatchAdded(
                    batch = firstOfTwo,
                    notice = ImportNotice.CodeRead(number = 1, total = 2, accounts = 2),
                ),
            )

            sut.runWith(Intent.OnCodeRead(firstOfTwoText))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `first code of two does not open the review`() =
        with(emptyScope) {
            val expected = emptyList<Action>()

            sut.runWith(Intent.OnCodeRead(firstOfTwoText))
            val actual = forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `last code is kept without a notice`() =
        with(firstReadScope) {
            val expected = listOf(
                Message.CodeRead(secondOfTwoText),
                Message.BatchAdded(batch = secondOfTwo, notice = null),
            )

            sut.runWith(Intent.OnCodeRead(secondOfTwoText))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `last code opens the review`() =
        with(firstReadScope) {
            val expected = listOf(Action.PrepareReview)

            sut.runWith(Intent.OnCodeRead(secondOfTwoText))
            val actual = forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `last code opens the review again after the review failed`() =
        with(reviewFailedScope) {
            val expected = listOf(Action.PrepareReview)

            sut.runWith(Intent.OnCodeRead(secondOfTwoText))
            val actual = forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `codes of one export arrive in any order`() =
        with(secondReadScope) {
            val expected = listOf(Action.PrepareReview)

            sut.runWith(Intent.OnCodeRead(firstOfTwoText))
            val actual = forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `code with a read index is not kept again`() =
        with(firstReadAfterSecondScope) {
            val expected = listOf(Message.CodeRead(firstOfTwoText))

            sut.runWith(Intent.OnCodeRead(firstOfTwoText))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `the text read last is ignored`() =
        with(sameTextScope) {
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnCodeRead(firstOfTwoText))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `code from another export shows a notice and is not kept`() =
        with(secondReadScope) {
            val expected = listOf(
                Message.CodeRead(otherExportText),
                Message.NoticeShown(ImportNotice.AnotherExport),
            )

            sut.runWith(Intent.OnCodeRead(otherExportText))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `other text shows the not a transfer code notice`() =
        with(emptyScope) {
            val expected = listOf(
                Message.CodeRead("hello"),
                Message.NoticeShown(ImportNotice.NotATransferCode),
            )

            sut.runWith(Intent.OnCodeRead("hello"))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `code with an index outside its size shows the not a transfer code notice`() =
        with(emptyScope) {
            val expected = listOf(
                Message.CodeRead(badIndexText),
                Message.NoticeShown(ImportNotice.NotATransferCode),
            )

            sut.runWith(Intent.OnCodeRead(badIndexText))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `code without accounts counts as read`() =
        with(emptyScope) {
            val expected = listOf(
                Message.CodeRead(emptyBatchText),
                Message.BatchAdded(
                    batch = GoogleMigrationResult.Batch(
                        id = 558,
                        index = 0,
                        size = 2,
                        accounts = emptyList(),
                    ),
                    notice = ImportNotice.CodeRead(number = 1, total = 2, accounts = 0),
                ),
            )

            sut.runWith(Intent.OnCodeRead(emptyBatchText))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `codes are ignored while the missing codes are shown`() =
        with(sheetShownScope) {
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnCodeRead(firstOfTwoText))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
