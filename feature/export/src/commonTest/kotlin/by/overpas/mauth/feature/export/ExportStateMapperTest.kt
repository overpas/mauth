package by.overpas.mauth.feature.export

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
import by.overpas.mauth.core.otp.migration.TransferCodeText
import by.overpas.mauth.feature.export.session.ExportAccount
import by.overpas.mauth.feature.export.session.ExportCode
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import by.overpas.mauth.feature.export.session.ExportSessionStore.Step
import by.overpas.mauth.feature.export.session.ExportSessionStore.Way
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class ExportStateMapperTest {

    private val encoder = GoogleMigrationEncoder(batchIdSource = { 1 })

    private val totp = ExportAccount(
        id = "a",
        issuer = "Alpha",
        name = "alice",
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("AAAAAAAAAA".encodeToByteArray()),
            period = 30.seconds,
        ),
        isExportable = true,
    )
    private val hotp = ExportAccount(
        id = "h",
        issuer = "Hotel",
        name = "hank",
        config = HotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 8,
            secret = Secret("HHHHHHHHHH".encodeToByteArray()),
            counter = 3L,
        ),
        isExportable = true,
    )
    private val slow = ExportAccount(
        id = "s",
        issuer = "Slow",
        name = "sam",
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("SSSSSSSSSS".encodeToByteArray()),
            period = 60.seconds,
        ),
        isExportable = false,
    )

    @Test
    fun `exportable accounts become ticked items`() {
        val sut = State(
            accounts = listOf(totp, hotp, slow),
            tickedIds = setOf("a"),
        )
        val expected = listOf(
            ExportAccountItem(
                id = "a",
                title = "Alpha",
                subtitle = "alice",
                initial = "A",
                type = ExportAccountType.TotpPeriod(seconds = 30L),
                isTicked = true,
            ),
            ExportAccountItem(
                id = "h",
                title = "Hotel",
                subtitle = "hank",
                initial = "H",
                type = ExportAccountType.Hotp,
                isTicked = false,
            ),
        )

        val actual = sut.toExportState(encoder).choose.items

        assertEquals(expected, actual)
    }

    @Test
    fun `other accounts become unavailable items`() {
        val sut = State(accounts = listOf(totp, slow), tickedIds = setOf("a"))
        val expected = listOf(
            ExportAccountItem(
                id = "s",
                title = "Slow",
                subtitle = "sam",
                initial = "S",
                type = ExportAccountType.TotpPeriod(seconds = 60L),
                isTicked = false,
            ),
        )

        val actual = sut.toExportState(encoder).choose.unavailable

        assertEquals(expected, actual)
    }

    @Test
    fun `ticked count and total count follow the exportable accounts`() {
        val sut = State(
            accounts = listOf(totp, hotp, slow),
            tickedIds = setOf("a"),
        )
        val expected = "1 of 2"

        val choose = sut.toExportState(encoder).choose
        val actual = "${choose.tickedCount} of ${choose.totalCount}"

        assertEquals(expected, actual)
    }

    @Test
    fun `code count follows the ticked accounts`() {
        val accounts = List(24) { index -> totp.copy(id = "id-$index") }
        val sut = State(
            accounts = accounts,
            tickedIds = accounts.map(ExportAccount::id).toSet(),
        )
        val expected = 3

        val actual = sut.toExportState(encoder).choose.codeCount

        assertEquals(expected, actual)
    }

    @Test
    fun `tick all is unavailable without exportable accounts`() {
        val sut = State(accounts = listOf(slow))
        val isTickAllAvailable = sut.toExportState(encoder).choose.isTickAllAvailable

        assertFalse(isTickAllAvailable)
    }

    @Test
    fun `tick all is available with exportable accounts`() {
        val sut = State(accounts = listOf(totp, slow))
        val isTickAllAvailable = sut.toExportState(encoder).choose.isTickAllAvailable

        assertTrue(isTickAllAvailable)
    }

    @Test
    fun `tick all is offered when not all accounts are ticked`() {
        val sut = State(accounts = listOf(totp, hotp), tickedIds = setOf("a"))
        val isTickAllShown = sut.toExportState(encoder).choose.isTickAllShown

        assertTrue(isTickAllShown)
    }

    @Test
    fun `untick all is offered when all accounts are ticked`() {
        val sut = State(
            accounts = listOf(totp, hotp, slow),
            tickedIds = setOf("a", "h"),
        )
        val isTickAllShown = sut.toExportState(encoder).choose.isTickAllShown

        assertFalse(isTickAllShown)
    }

    @Test
    fun `show is disabled without a tick`() {
        val sut = State(accounts = listOf(totp, hotp), tickedIds = emptySet())
        val isShowEnabled = sut.toExportState(encoder).choose.isShowEnabled

        assertFalse(isShowEnabled)
    }

    @Test
    fun `show is enabled with a tick`() {
        val sut = State(accounts = listOf(totp, hotp), tickedIds = setOf("h"))
        val isShowEnabled = sut.toExportState(encoder).choose.isShowEnabled

        assertTrue(isShowEnabled)
    }

    @Test
    fun `current code becomes the codes state`() {
        val sut = State(
            codes = listOf(
                ExportCode(TransferCodeText("one"), 10),
                ExportCode(TransferCodeText("two"), 4),
            ),
            codeIndex = 1,
        )
        val expected = ExportCodesState(
            text = TransferCodeText("two"),
            number = 2,
            total = 2,
            accountCount = 4,
            marks = listOf(false, true),
            isPreviousShown = true,
            isPreviousEnabled = true,
            isLastCode = true,
        )

        val actual = sut.toExportState(encoder).codes

        assertEquals(expected, actual)
    }

    @Test
    fun `no codes give an empty codes state`() {
        val sut = State()
        val expected = ExportCodesState()

        val actual = sut.toExportState(encoder).codes

        assertEquals(expected, actual)
    }

    @Test
    fun `step becomes the export step`() {
        val sut = State(step = Step.Codes)
        val expected = ExportStep.Codes

        val actual = sut.toExportState(encoder).step

        assertEquals(expected, actual)
    }

    @Test
    fun `warning flag is kept`() {
        val sut = State(isWarningShown = true)
        val isWarningShown = sut.toExportState(encoder).isWarningShown

        assertTrue(isWarningShown)
    }

    @Test
    fun `totp account with other digits shows its digits`() {
        val eightDigits = totp.copy(
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 8,
                secret = Secret("EEEEEEEEEE".encodeToByteArray()),
                period = 30.seconds,
            ),
        )
        val sut = State(accounts = listOf(eightDigits))
        val expected = ExportAccountType.TotpDigits(digits = 8)

        val actual = sut.toExportState(encoder)
            .choose
            .items
            .single()
            .type

        assertEquals(expected, actual)
    }

    @Test
    fun `account without issuer shows its name as the title`() {
        val sut = State(accounts = listOf(totp.copy(issuer = null)))
        val expected = "alice"

        val actual = sut.toExportState(encoder)
            .choose
            .items
            .single()
            .title

        assertEquals(expected, actual)
    }

    @Test
    fun `account without issuer has no subtitle`() {
        val sut = State(accounts = listOf(totp.copy(issuer = null)))

        val actual = sut.toExportState(encoder)
            .choose
            .items
            .single()
            .subtitle

        assertNull(actual)
    }

    @Test
    fun `one code shows no previous button`() {
        val sut = State(codes = listOf(ExportCode(TransferCodeText("one"), 1)))
        val isPreviousShown = sut.toExportState(encoder).codes.isPreviousShown

        assertFalse(isPreviousShown)
    }

    @Test
    fun `first of two codes disables previous`() {
        val sut = State(
            codes = listOf(
                ExportCode(TransferCodeText("one"), 1),
                ExportCode(TransferCodeText("two"), 1),
            ),
        )
        val isPreviousEnabled = sut.toExportState(encoder).codes.isPreviousEnabled

        assertFalse(isPreviousEnabled)
    }

    @Test
    fun `first of two codes is not the last code`() {
        val sut = State(
            codes = listOf(
                ExportCode(TransferCodeText("one"), 1),
                ExportCode(TransferCodeText("two"), 1),
            ),
        )
        val isLastCode = sut.toExportState(encoder).codes.isLastCode

        assertFalse(isLastCode)
    }

    @Test
    fun `single codes count every account and have none unavailable`() {
        val sut = State(
            accounts = listOf(totp, hotp, slow),
            tickedIds = setOf("a", "h", "s"),
            way = Way.SingleCodes,
        )
        val expected = "3 3 0"

        val choose = sut.toExportState(encoder).choose
        val actual = "${choose.totalCount} ${choose.items.size} ${choose.unavailable.size}"

        assertEquals(expected, actual)
    }

    @Test
    fun `single codes count equals the ticked count`() {
        val accounts = List(24) { index -> totp.copy(id = "id-$index") }
        val sut = State(
            accounts = accounts,
            tickedIds = accounts.map(ExportAccount::id).toSet(),
            way = Way.SingleCodes,
        )
        val expected = 24

        val actual = sut.toExportState(encoder).choose.codeCount

        assertEquals(expected, actual)
    }

    @Test
    fun `single code carries its account the way and the progress`() {
        val sut = State(
            codes = listOf(
                ExportCode(text = TransferCodeText("one"), accountCount = 1, account = totp),
                ExportCode(text = TransferCodeText("two"), accountCount = 1, account = hotp),
                ExportCode(text = TransferCodeText("three"), accountCount = 1, account = slow),
                ExportCode(text = TransferCodeText("four"), accountCount = 1, account = totp),
            ),
            codeIndex = 2,
            way = Way.SingleCodes,
        )
        val expected = ExportCodesState(
            way = ExportWay.SingleCodes,
            text = TransferCodeText("three"),
            number = 3,
            total = 4,
            accountCount = 1,
            marks = listOf(false, false, true, false),
            progress = 0.75f,
            account = ExportAccountItem(
                id = "s",
                title = "Slow",
                subtitle = "sam",
                initial = "S",
                type = ExportAccountType.TotpPeriod(seconds = 60L),
                isTicked = false,
            ),
            isPreviousShown = true,
            isPreviousEnabled = true,
            isLastCode = false,
        )

        val actual = sut.toExportState(encoder).codes

        assertEquals(expected, actual)
    }
}
