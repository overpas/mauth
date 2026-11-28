package by.overpas.mauth.core.otp.migration

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class GoogleMigrationEncoderTest {

    private val parser = GoogleMigrationParser()
    private val sut = GoogleMigrationEncoder(batchIdSource = { 777 })

    @Test
    fun `totp account survives the round trip`() {
        val account = GoogleMigrationAccount.Supported(
            name = "alice@example.com",
            issuer = "Example",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                digits = 8,
                secret = Secret(byteArrayOf(-1, 0, 62, 63, -34, -83, -66, -17)),
                period = 30.seconds,
            ),
        )
        val expected = listOf(account)

        val text = sut.encode(listOf(account)).single().text.value
        val actual = (parser.parse(text) as GoogleMigrationResult.Batch).accounts

        assertEquals(expected, actual)
    }

    @Test
    fun `hotp account keeps its counter in the round trip`() {
        val account = GoogleMigrationAccount.Supported(
            name = "bob",
            issuer = "Acme",
            config = HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA512,
                digits = 6,
                secret = Secret("12345678901234567890".encodeToByteArray()),
                counter = 4_000_000_007L,
            ),
        )
        val expected = listOf(account)

        val text = sut.encode(listOf(account)).single().text.value
        val actual = (parser.parse(text) as GoogleMigrationResult.Batch).accounts

        assertEquals(expected, actual)
    }

    @Test
    fun `name with a colon survives the round trip`() {
        val account = GoogleMigrationAccount.Supported(
            name = "team:alice",
            issuer = "Example",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = Secret("Hello!".encodeToByteArray()),
                period = 30.seconds,
            ),
        )
        val expected = listOf(account)

        val text = sut.encode(listOf(account)).single().text.value
        val actual = (parser.parse(text) as GoogleMigrationResult.Batch).accounts

        assertEquals(expected, actual)
    }

    @Test
    fun `account without issuer survives the round trip`() {
        val account = GoogleMigrationAccount.Supported(
            name = "alice",
            issuer = null,
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = Secret("Hello!".encodeToByteArray()),
                period = 30.seconds,
            ),
        )
        val expected = listOf(account)

        val text = sut.encode(listOf(account)).single().text.value
        val actual = (parser.parse(text) as GoogleMigrationResult.Batch).accounts

        assertEquals(expected, actual)
    }

    @Test
    fun `account without name survives the round trip`() {
        val account = GoogleMigrationAccount.Supported(
            name = null,
            issuer = "Example",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = Secret("Hello!".encodeToByteArray()),
                period = 30.seconds,
            ),
        )
        val expected = listOf(account)

        val text = sut.encode(listOf(account)).single().text.value
        val actual = (parser.parse(text) as GoogleMigrationResult.Batch).accounts

        assertEquals(expected, actual)
    }

    @Test
    fun `text has the transfer code prefix`() {
        val account = GoogleMigrationAccount.Supported(
            name = "alice",
            issuer = "Example",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = Secret(byteArrayOf(-5, -1, -2)),
                period = 30.seconds,
            ),
        )

        val text = sut.encode(listOf(account)).single().text.value
        val hasPrefix = text.startsWith("otpauth-migration://offline?data=")

        assertTrue(hasPrefix)
    }

    @Test
    fun `data value has no characters that need escaping in a query`() {
        val account = GoogleMigrationAccount.Supported(
            name = "alice",
            issuer = "Example",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = Secret(byteArrayOf(-5, -1, -2)),
                period = 30.seconds,
            ),
        )

        val text = sut.encode(listOf(account)).single().text.value
        val isClean = text.substringAfter("data=").none { char -> char in "+/=" }

        assertTrue(isClean)
    }

    @Test
    fun `24 accounts give 3 codes of 10 and 10 and 4 accounts`() {
        val accounts = List(24) { index ->
            GoogleMigrationAccount.Supported(
                name = "user$index",
                issuer = "Example",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("secret$index".encodeToByteArray()),
                    period = 30.seconds,
                ),
            )
        }
        val expected = listOf("1 of 3: 10", "2 of 3: 10", "3 of 3: 4")

        val codes = sut.encode(accounts)
        val batches = codes.map { code ->
            parser.parse(code.text.value) as GoogleMigrationResult.Batch
        }
        val actual = batches.map { batch ->
            "${batch.index + 1} of ${batch.size}: ${batch.accounts.size}"
        }

        assertEquals(expected, actual)
    }

    @Test
    fun `24 accounts give codes with one batch id`() {
        val accounts = List(24) { index ->
            GoogleMigrationAccount.Supported(
                name = "user$index",
                issuer = "Example",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("secret$index".encodeToByteArray()),
                    period = 30.seconds,
                ),
            )
        }
        val expected = listOf(777)

        val codes = sut.encode(accounts)
        val batches = codes.map { code ->
            parser.parse(code.text.value) as GoogleMigrationResult.Batch
        }
        val actual = batches.map { batch -> batch.id }.distinct()

        assertEquals(expected, actual)
    }

    @Test
    fun `24 accounts keep their order across the codes`() {
        val expected = List(24) { index ->
            GoogleMigrationAccount.Supported(
                name = "user$index",
                issuer = "Example",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("secret$index".encodeToByteArray()),
                    period = 30.seconds,
                ),
            )
        }

        val codes = sut.encode(expected)
        val batches = codes.map { code ->
            parser.parse(code.text.value) as GoogleMigrationResult.Batch
        }
        val actual = batches.flatMap { batch -> batch.accounts }

        assertEquals(expected, actual)
    }

    @Test
    fun `no accounts give no codes`() {
        val expected = emptyList<GoogleMigrationCode>()

        val actual = sut.encode(emptyList())

        assertEquals(expected, actual)
    }

    @Test
    fun `24 accounts give codes that count 10 and 10 and 4 accounts`() {
        val accounts = List(24) { index ->
            GoogleMigrationAccount.Supported(
                name = "user$index",
                issuer = "Example",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("secret$index".encodeToByteArray()),
                    period = 30.seconds,
                ),
            )
        }
        val expected = listOf(10, 10, 4)

        val actual = sut.encode(accounts).map(GoogleMigrationCode::accountCount)

        assertEquals(expected, actual)
    }

    @Test
    fun `10 accounts need 1 code`() {
        val expected = 1

        val actual = sut.codeCount(10)

        assertEquals(expected, actual)
    }

    @Test
    fun `11 accounts need 2 codes`() {
        val expected = 2

        val actual = sut.codeCount(11)

        assertEquals(expected, actual)
    }

    @Test
    fun `no accounts need no codes`() {
        val expected = 0

        val actual = sut.codeCount(0)

        assertEquals(expected, actual)
    }
}
