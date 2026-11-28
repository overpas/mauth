package by.overpas.mauth.feature.add.importing.session

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.migration.GoogleMigrationAccount
import by.overpas.mauth.feature.add.importing.FakeOtpDb
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class ReviewBuilderTest {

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
    private val aliceAgain = alice.copy(name = "alice again")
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
    private val broken = GoogleMigrationAccount.Unsupported(name = "dave", issuer = "Delta")
    private val otpDb = FakeOtpDb()
    private val sut = ReviewBuilder(otpDb)

    @Test
    fun `new accounts are listed in the order of the codes`() =
        runTest {
            val expected = listOf(
                ReviewAccount(key = 0, account = alice),
                ReviewAccount(key = 1, account = bob),
            )

            val actual = sut.build(mapOf(1 to listOf(bob), 0 to listOf(alice))).fresh

            assertEquals(expected, actual)
        }

    @Test
    fun `account with a known secret is skipped`() =
        runTest {
            otpDb.add(
                OtpInfo(id = "known", name = "alice", issuer = "Alpha", config = alice.config),
            )
            val expected = listOf(ReviewAccount(key = 0, account = alice))

            val actual = sut.build(mapOf(0 to listOf(alice, bob))).skipped

            assertEquals(expected, actual)
        }

    @Test
    fun `account with a known secret is not new`() =
        runTest {
            otpDb.add(
                OtpInfo(id = "known", name = "alice", issuer = "Alpha", config = alice.config),
            )
            val expected = listOf(ReviewAccount(key = 1, account = bob))

            val actual = sut.build(mapOf(0 to listOf(alice, bob))).fresh

            assertEquals(expected, actual)
        }

    @Test
    fun `accounts with one secret in an export are listed once`() =
        runTest {
            val expected = listOf(ReviewAccount(key = 0, account = alice))

            val actual = sut.build(mapOf(0 to listOf(alice), 1 to listOf(aliceAgain))).fresh

            assertEquals(expected, actual)
        }

    @Test
    fun `accounts that cannot be used are listed apart`() =
        runTest {
            val expected = listOf(broken)

            val actual = sut.build(mapOf(0 to listOf(alice, broken))).unsupported

            assertEquals(expected, actual)
        }
}
