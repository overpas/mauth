package by.overpas.mauth.feature.add.importing.session

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.migration.GoogleMigrationAccount
import by.overpas.mauth.core.otp.migration.GoogleMigrationResult
import by.overpas.mauth.feature.add.importing.ImportNotice
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Step
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class ImportSessionStoreTest {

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
    private val bob = alice.copy(name = "bob")
    private val review = ReviewData(
        fresh = listOf(
            ReviewAccount(key = 0, account = alice),
            ReviewAccount(key = 1, account = bob),
        ),
        skipped = emptyList(),
        unsupported = emptyList(),
    )
    private val sut = ImportSessionStore.reducer

    @Test
    fun `read text is kept`() {
        val state = State()
        val expected = State(lastReadText = "text")

        val actual = sut(state, Message.CodeRead("text"))

        assertEquals(expected, actual)
    }

    @Test
    fun `notice is shown`() {
        val state = State()
        val expected = State(notice = ImportNotice.AnotherExport)

        val actual = sut(state, Message.NoticeShown(ImportNotice.AnotherExport))

        assertEquals(expected, actual)
    }

    @Test
    fun `failed review shows the notice and forgets the read text`() {
        val state = State(lastReadText = "text")
        val expected = State(notice = ImportNotice.ReviewFailed)

        val actual = sut(state, Message.ReviewFailed)

        assertEquals(expected, actual)
    }

    @Test
    fun `batch is added to the read ones`() {
        val batch = GoogleMigrationResult.Batch(
            id = 5,
            index = 1,
            size = 3,
            accounts = listOf(alice),
        )
        val notice = ImportNotice.CodeRead(number = 2, total = 3, accounts = 1)
        val state = State(batchId = 5, batchSize = 3, batches = mapOf(0 to listOf(bob)))
        val expected = State(
            batchId = 5,
            batchSize = 3,
            batches = mapOf(0 to listOf(bob), 1 to listOf(alice)),
            notice = notice,
        )

        val actual = sut(state, Message.BatchAdded(batch = batch, notice = notice))

        assertEquals(expected, actual)
    }

    @Test
    fun `torch toggles`() {
        val state = State(isTorchOn = false)
        val expected = State(isTorchOn = true)

        val actual = sut(state, Message.TorchToggled)

        assertEquals(expected, actual)
    }

    @Test
    fun `torch goes off when it is not available`() {
        val state = State(isTorchOn = true, isTorchAvailable = true)
        val expected = State(isTorchOn = false, isTorchAvailable = false)

        val actual = sut(state, Message.TorchAvailabilityChanged(isAvailable = false))

        assertEquals(expected, actual)
    }

    @Test
    fun `missing codes show`() {
        val state = State()
        val expected = State(isMissingCodesShown = true)

        val actual = sut(state, Message.MissingCodesShown)

        assertEquals(expected, actual)
    }

    @Test
    fun `missing codes hide`() {
        val state = State(isMissingCodesShown = true)
        val expected = State(isMissingCodesShown = false)

        val actual = sut(state, Message.MissingCodesHidden)

        assertEquals(expected, actual)
    }

    @Test
    fun `prepared review has every new account ticked`() {
        val state = State(isMissingCodesShown = true, hasImportFailed = true)
        val expected = State(review = review, tickedKeys = setOf(0, 1), step = Step.Review)

        val actual = sut(state, Message.ReviewPrepared(review))

        assertEquals(expected, actual)
    }

    @Test
    fun `prepared review opens the review`() {
        val state = State(step = Step.TransferScanner)
        val expected = Step.Review

        val actual = sut(state, Message.ReviewPrepared(review)).step

        assertEquals(expected, actual)
    }

    @Test
    fun `step changes`() {
        val state = State(step = Step.GoogleSteps)
        val expected = State(step = Step.TransferScanner)

        val actual = sut(state, Message.StepChanged(Step.TransferScanner))

        assertEquals(expected, actual)
    }

    @Test
    fun `ticked account is unticked`() {
        val state = State(review = review, tickedKeys = setOf(0, 1))
        val expected = State(review = review, tickedKeys = setOf(1))

        val actual = sut(state, Message.TickToggled(key = 0))

        assertEquals(expected, actual)
    }

    @Test
    fun `unticked account is ticked`() {
        val state = State(review = review, tickedKeys = setOf(1))
        val expected = State(review = review, tickedKeys = setOf(0, 1))

        val actual = sut(state, Message.TickToggled(key = 0))

        assertEquals(expected, actual)
    }

    @Test
    fun `all accounts are ticked when some are not`() {
        val state = State(review = review, tickedKeys = setOf(1))
        val expected = State(review = review, tickedKeys = setOf(0, 1))

        val actual = sut(state, Message.AllTickToggled)

        assertEquals(expected, actual)
    }

    @Test
    fun `all accounts are unticked when all are ticked`() {
        val state = State(review = review, tickedKeys = setOf(0, 1))
        val expected = State(review = review, tickedKeys = emptySet())

        val actual = sut(state, Message.AllTickToggled)

        assertEquals(expected, actual)
    }

    @Test
    fun `import starts`() {
        val state = State(hasImportFailed = true)
        val expected = State(isImporting = true, hasImportFailed = false)

        val actual = sut(state, Message.ImportStarted)

        assertEquals(expected, actual)
    }

    @Test
    fun `import fails and keeps the ticks`() {
        val state = State(review = review, tickedKeys = setOf(0), isImporting = true)
        val expected = State(
            review = review,
            tickedKeys = setOf(0),
            isImporting = false,
            hasImportFailed = true,
        )

        val actual = sut(state, Message.ImportFailed)

        assertEquals(expected, actual)
    }

    @Test
    fun `session is cleared`() {
        val state = State(
            batchId = 5,
            batchSize = 3,
            lastReadText = "text",
            review = review,
            tickedKeys = setOf(0),
            step = Step.Review,
        )
        val expected = State()

        val actual = sut(state, Message.Cleared)

        assertEquals(expected, actual)
    }
}
