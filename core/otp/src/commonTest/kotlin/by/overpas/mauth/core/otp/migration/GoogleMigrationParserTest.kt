package by.overpas.mauth.core.otp.migration

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class GoogleMigrationParserTest {

    private val secret = Secret("Hello!".encodeToByteArray() + byteArrayOf(-34, -83, -66, -17))
    private val sut = GoogleMigrationParser()

    @Test
    fun `batch with two accounts keeps its position and accounts`() {
        val text = "otpauth-migration://offline?data=" +
            "Ci4KCkhlbGxvId6tvu8SEWFsaWNlQGV4YW1wbGUuY29tGgdFeGFtcGxlIAEoATACCicKFDEyMzQ1Njc4OTAx" +
            "MjM0NTY3ODkwEgNib2IaBEFjbWUgAigCMAIQARgCKLlg"
        val expected = GoogleMigrationResult.Batch(
            id = 12_345,
            index = 0,
            size = 2,
            accounts = listOf(
                GoogleMigrationAccount.Supported(
                    name = "alice@example.com",
                    issuer = "Example",
                    config = TotpConfig(
                        hashingAlgorithm = HashingAlgorithm.SHA1,
                        digits = 6,
                        secret = secret,
                        period = 30.seconds,
                    ),
                ),
                GoogleMigrationAccount.Supported(
                    name = "bob",
                    issuer = "Acme",
                    config = TotpConfig(
                        hashingAlgorithm = HashingAlgorithm.SHA256,
                        digits = 8,
                        secret = Secret("12345678901234567890".encodeToByteArray()),
                        period = 30.seconds,
                    ),
                ),
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `hotp account keeps its counter`() {
        val text = "otpauth-migration://offline?data=" +
            "CiQKCkhlbGxvId6tvu8SBWFsaWNlGgdFeGFtcGxlIAEoATABOAcQARgBKLlg"
        val expected = GoogleMigrationResult.Batch(
            id = 12_345,
            index = 0,
            size = 1,
            accounts = listOf(
                GoogleMigrationAccount.Supported(
                    name = "alice",
                    issuer = "Example",
                    config = HotpConfig(
                        hashingAlgorithm = HashingAlgorithm.SHA1,
                        digits = 6,
                        secret = secret,
                        counter = 7L,
                    ),
                ),
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `hotp account with a negative counter is unsupported`() {
        val text = "otpauth-migration://offline?data=" +
            "Ci0KCkhlbGxvId6tvu8SBWFsaWNlGgdFeGFtcGxlIAEoATABOP%2F%2F%2F%2F%2F%2F%2F%2F%2F%2F%2FwEQARgBKLlg"
        val expected = GoogleMigrationResult.Batch(
            id = 12_345,
            index = 0,
            size = 1,
            accounts = listOf(
                GoogleMigrationAccount.Unsupported(name = "alice", issuer = "Example"),
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `sha512 algorithm is supported`() {
        val text = "otpauth-migration://offline?data=" +
            "CiIKCkhlbGxvId6tvu8SBWFsaWNlGgdFeGFtcGxlIAMoATACEAEYASi5YA%3D%3D"
        val expected = GoogleMigrationResult.Batch(
            id = 12_345,
            index = 0,
            size = 1,
            accounts = listOf(
                GoogleMigrationAccount.Supported(
                    name = "alice",
                    issuer = "Example",
                    config = TotpConfig(
                        hashingAlgorithm = HashingAlgorithm.SHA512,
                        digits = 6,
                        secret = secret,
                        period = 30.seconds,
                    ),
                ),
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `name with issuer prefix and no issuer gives the issuer`() {
        val text = "otpauth-migration://offline?data=" +
            "CiMKCkhlbGxvId6tvu8SDUV4YW1wbGU6YWxpY2UaACABKAEwAhABGAEouWA%3D"
        val expected = GoogleMigrationResult.Batch(
            id = 12_345,
            index = 0,
            size = 1,
            accounts = listOf(
                GoogleMigrationAccount.Supported(
                    name = "alice",
                    issuer = "Example",
                    config = TotpConfig(
                        hashingAlgorithm = HashingAlgorithm.SHA1,
                        digits = 6,
                        secret = secret,
                        period = 30.seconds,
                    ),
                ),
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `md5 algorithm is unsupported`() {
        val text = "otpauth-migration://offline?data=" +
            "CiIKCkhlbGxvId6tvu8SBWFsaWNlGgdFeGFtcGxlIAQoATACEAEYASi5YA%3D%3D"
        val expected = GoogleMigrationResult.Batch(
            id = 12_345,
            index = 0,
            size = 1,
            accounts = listOf(
                GoogleMigrationAccount.Unsupported(name = "alice", issuer = "Example"),
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `empty secret is unsupported`() {
        val text = "otpauth-migration://offline?data=" +
            "ChgKABIFYWxpY2UaB0V4YW1wbGUgASgBMAIQARgBKLlg"
        val expected = GoogleMigrationResult.Batch(
            id = 12_345,
            index = 0,
            size = 1,
            accounts = listOf(
                GoogleMigrationAccount.Unsupported(name = "alice", issuer = "Example"),
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `unknown type is unsupported`() {
        val text = "otpauth-migration://offline?data=" +
            "CiAKCkhlbGxvId6tvu8SBWFsaWNlGgdFeGFtcGxlIAEoARABGAEouWA%3D"
        val expected = GoogleMigrationResult.Batch(
            id = 12_345,
            index = 0,
            size = 1,
            accounts = listOf(
                GoogleMigrationAccount.Unsupported(name = "alice", issuer = "Example"),
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `data without padding is read`() {
        val text = "otpauth-migration://offline?data=" +
            "CiIKCkhlbGxvId6tvu8SBWFsaWNlGgdFeGFtcGxlIAEoATACEAEYASi5YA"
        val expected = GoogleMigrationResult.Batch(
            id = 12_345,
            index = 0,
            size = 1,
            accounts = listOf(
                GoogleMigrationAccount.Supported(
                    name = "alice",
                    issuer = "Example",
                    config = TotpConfig(
                        hashingAlgorithm = HashingAlgorithm.SHA1,
                        digits = 6,
                        secret = secret,
                        period = 30.seconds,
                    ),
                ),
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `plus sign in data is kept`() {
        val text = "otpauth-migration://offline?data=" +
            "ChUKB/++++++++8SAWEaAUkgASgBMAIQARgBKLlg"
        val expected = GoogleMigrationResult.Batch(
            id = 12_345,
            index = 0,
            size = 1,
            accounts = listOf(
                GoogleMigrationAccount.Supported(
                    name = "a",
                    issuer = "I",
                    config = TotpConfig(
                        hashingAlgorithm = HashingAlgorithm.SHA1,
                        digits = 6,
                        secret = Secret(byteArrayOf(-1, -66, -5, -17, -66, -5, -17)),
                        period = 30.seconds,
                    ),
                ),
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `otpauth uri is not a transfer code`() {
        val text = "otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP"

        val actual = sut.parse(text)

        assertEquals(GoogleMigrationResult.NotATransferCode, actual)
    }

    @Test
    fun `bad base64 is not a transfer code`() {
        val text = "otpauth-migration://offline?data=" +
            "!!!not-base64!!!"

        val actual = sut.parse(text)

        assertEquals(GoogleMigrationResult.NotATransferCode, actual)
    }
}
