package by.overpas.mauth.feature.export

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.feature.export.session.ExportAccount
import by.overpas.mauth.feature.export.session.ExportCode
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import by.overpas.mauth.feature.export.session.ExportSessionStore.Step
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class ExportStateMapperTest {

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
            accountsPerCode = 10,
            accounts = listOf(totp, hotp, slow),
            tickedIds = setOf("a"),
        )
        val expected = listOf(
            ExportAccountItem(
                id = "a",
                issuer = "Alpha",
                name = "alice",
                type = ExportAccountType(
                    kind = OtpType.TOTP,
                    digits = 6,
                    periodSeconds = 30L,
                ),
                isTicked = true,
            ),
            ExportAccountItem(
                id = "h",
                issuer = "Hotel",
                name = "hank",
                type = ExportAccountType(
                    kind = OtpType.HOTP,
                    digits = 8,
                    periodSeconds = 0L,
                ),
                isTicked = false,
            ),
        )

        val actual = sut.toExportState().choose.items

        assertEquals(expected, actual)
    }

    @Test
    fun `other accounts become unavailable items`() {
        val sut = State(accountsPerCode = 10, accounts = listOf(totp, slow), tickedIds = setOf("a"))
        val expected = listOf(
            ExportAccountItem(
                id = "s",
                issuer = "Slow",
                name = "sam",
                type = ExportAccountType(
                    kind = OtpType.TOTP,
                    digits = 6,
                    periodSeconds = 60L,
                ),
                isTicked = false,
            ),
        )

        val actual = sut.toExportState().choose.unavailable

        assertEquals(expected, actual)
    }

    @Test
    fun `ticked count and total count follow the exportable accounts`() {
        val sut = State(
            accountsPerCode = 10,
            accounts = listOf(totp, hotp, slow),
            tickedIds = setOf("a"),
        )
        val expected = "1 of 2"

        val choose = sut.toExportState().choose
        val actual = "${choose.tickedCount} of ${choose.totalCount}"

        assertEquals(expected, actual)
    }

    @Test
    fun `code count rounds up by accounts per code`() {
        val accounts = List(24) { index -> totp.copy(id = "id-$index") }
        val sut = State(
            accountsPerCode = 10,
            accounts = accounts,
            tickedIds = accounts.map(ExportAccount::id).toSet(),
        )
        val expected = 3

        val actual = sut.toExportState().choose.codeCount

        assertEquals(expected, actual)
    }

    @Test
    fun `ten accounts need one code`() {
        val accounts = List(10) { index -> totp.copy(id = "id-$index") }
        val sut = State(
            accountsPerCode = 10,
            accounts = accounts,
            tickedIds = accounts.map(ExportAccount::id).toSet(),
        )
        val expected = 1

        val actual = sut.toExportState().choose.codeCount

        assertEquals(expected, actual)
    }

    @Test
    fun `eleven accounts need two codes`() {
        val accounts = List(11) { index -> totp.copy(id = "id-$index") }
        val sut = State(
            accountsPerCode = 10,
            accounts = accounts,
            tickedIds = accounts.map(ExportAccount::id).toSet(),
        )
        val expected = 2

        val actual = sut.toExportState().choose.codeCount

        assertEquals(expected, actual)
    }

    @Test
    fun `tick all is unavailable without exportable accounts`() {
        val sut = State(accountsPerCode = 10, accounts = listOf(slow))
        val isTickAllAvailable = sut.toExportState().choose.isTickAllAvailable

        assertFalse(isTickAllAvailable)
    }

    @Test
    fun `tick all is available with exportable accounts`() {
        val sut = State(accountsPerCode = 10, accounts = listOf(totp, slow))
        val isTickAllAvailable = sut.toExportState().choose.isTickAllAvailable

        assertTrue(isTickAllAvailable)
    }

    @Test
    fun `tick all is offered when not all accounts are ticked`() {
        val sut = State(accountsPerCode = 10, accounts = listOf(totp, hotp), tickedIds = setOf("a"))
        val isTickAllShown = sut.toExportState().choose.isTickAllShown

        assertTrue(isTickAllShown)
    }

    @Test
    fun `untick all is offered when all accounts are ticked`() {
        val sut = State(
            accountsPerCode = 10,
            accounts = listOf(totp, hotp, slow),
            tickedIds = setOf("a", "h"),
        )
        val isTickAllShown = sut.toExportState().choose.isTickAllShown

        assertFalse(isTickAllShown)
    }

    @Test
    fun `show is disabled without a tick`() {
        val sut = State(accountsPerCode = 10, accounts = listOf(totp, hotp), tickedIds = emptySet())
        val isShowEnabled = sut.toExportState().choose.isShowEnabled

        assertFalse(isShowEnabled)
    }

    @Test
    fun `show is enabled with a tick`() {
        val sut = State(accountsPerCode = 10, accounts = listOf(totp, hotp), tickedIds = setOf("h"))
        val isShowEnabled = sut.toExportState().choose.isShowEnabled

        assertTrue(isShowEnabled)
    }

    @Test
    fun `current code becomes the codes state`() {
        val sut = State(
            accountsPerCode = 10,
            codes = listOf(ExportCode("one", 10), ExportCode("two", 4)),
            codeIndex = 1,
        )
        val expected = ExportCodesState(text = "two", number = 2, total = 2, accountCount = 4)

        val actual = sut.toExportState().codes

        assertEquals(expected, actual)
    }

    @Test
    fun `no codes give an empty codes state`() {
        val sut = State(accountsPerCode = 10)
        val expected = ExportCodesState()

        val actual = sut.toExportState().codes

        assertEquals(expected, actual)
    }

    @Test
    fun `step becomes the export step`() {
        val sut = State(accountsPerCode = 10, step = Step.Codes)
        val expected = ExportStep.Codes

        val actual = sut.toExportState().step

        assertEquals(expected, actual)
    }

    @Test
    fun `warning flag is kept`() {
        val sut = State(accountsPerCode = 10, isWarningShown = true)
        val isWarningShown = sut.toExportState().isWarningShown

        assertTrue(isWarningShown)
    }
}
