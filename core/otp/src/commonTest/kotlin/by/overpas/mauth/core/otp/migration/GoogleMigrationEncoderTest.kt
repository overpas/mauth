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

        val text = sut.encode(listOf(account)).single()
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

        val text = sut.encode(listOf(account)).single()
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

        val text = sut.encode(listOf(account)).single()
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

        val text = sut.encode(listOf(account)).single()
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

        val text = sut.encode(listOf(account)).single()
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

        val text = sut.encode(listOf(account)).single()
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

        val text = sut.encode(listOf(account)).single()
        val isClean = text.substringAfter("data=").none { char -> char in "+/=" }

        assertTrue(isClean)
    }

    @Test
    fun `24 accounts give 3 texts of 10 and 10 and 4 accounts`() {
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

        val texts = sut.encode(accounts)
        val batches = texts.map { text -> parser.parse(text) as GoogleMigrationResult.Batch }
        val actual = batches.map { batch ->
            "${batch.index + 1} of ${batch.size}: ${batch.accounts.size}"
        }

        assertEquals(expected, actual)
    }

    @Test
    fun `24 accounts give texts with one batch id`() {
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

        val texts = sut.encode(accounts)
        val batches = texts.map { text -> parser.parse(text) as GoogleMigrationResult.Batch }
        val actual = batches.map { batch -> batch.id }.distinct()

        assertEquals(expected, actual)
    }

    @Test
    fun `24 accounts keep their order across the texts`() {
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

        val texts = sut.encode(expected)
        val batches = texts.map { text -> parser.parse(text) as GoogleMigrationResult.Batch }
        val actual = batches.flatMap { batch -> batch.accounts }

        assertEquals(expected, actual)
    }

    @Test
    fun `no accounts give no texts`() {
        val expected = emptyList<String>()

        val actual = sut.encode(emptyList())

        assertEquals(expected, actual)
    }
}
