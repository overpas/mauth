package by.overpas.mauth.core.otp

import by.overpas.mauth.core.otp.di.Totp
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createDynamicGraph
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private val SHA1_SEED = "12345678901234567890".encodeToByteArray()
private val SHA256_SEED = "12345678901234567890123456789012".encodeToByteArray()
private val SHA512_SEED =
    "1234567890123456789012345678901234567890123456789012345678901234".encodeToByteArray()

private data class TestData(
    val hashingAlgorithm: HashingAlgorithm,
    val secret: Secret,
    val digits: Int,
    val period: Duration,
    val epochSeconds: Long,
    val expected: String,
)

internal class TotpGeneratorTest {

    @Test
    fun `totp generated`() {
        listOf(
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                secret = Secret(SHA1_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 59L,
                expected = "94287082",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                secret = Secret(SHA256_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 59L,
                expected = "46119246",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA512,
                secret = Secret(SHA512_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 59L,
                expected = "90693936",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                secret = Secret(SHA1_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 1_111_111_109L,
                expected = "07081804",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                secret = Secret(SHA256_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 1_111_111_109L,
                expected = "68084774",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA512,
                secret = Secret(SHA512_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 1_111_111_109L,
                expected = "25091201",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                secret = Secret(SHA1_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 1_111_111_111L,
                expected = "14050471",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                secret = Secret(SHA256_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 1_111_111_111L,
                expected = "67062674",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA512,
                secret = Secret(SHA512_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 1_111_111_111L,
                expected = "99943326",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                secret = Secret(SHA1_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 1_234_567_890L,
                expected = "89005924",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                secret = Secret(SHA256_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 1_234_567_890L,
                expected = "91819424",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA512,
                secret = Secret(SHA512_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 1_234_567_890L,
                expected = "93441116",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                secret = Secret(SHA1_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 2_000_000_000L,
                expected = "69279037",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                secret = Secret(SHA256_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 2_000_000_000L,
                expected = "90698825",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA512,
                secret = Secret(SHA512_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 2_000_000_000L,
                expected = "38618901",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                secret = Secret(SHA1_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 20_000_000_000L,
                expected = "65353130",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                secret = Secret(SHA256_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 20_000_000_000L,
                expected = "77737706",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA512,
                secret = Secret(SHA512_SEED),
                digits = 8,
                period = 30.seconds,
                epochSeconds = 20_000_000_000L,
                expected = "47863826",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                secret = Secret(SHA1_SEED),
                digits = 6,
                period = 30.seconds,
                epochSeconds = 59L,
                expected = "287082",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                secret = Secret(SHA1_SEED),
                digits = 6,
                period = 30.seconds,
                epochSeconds = 1_111_111_109L,
                expected = "081804",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                secret = Secret(SHA256_SEED),
                digits = 6,
                period = 30.seconds,
                epochSeconds = 30L,
                expected = "119246",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                secret = Secret(SHA1_SEED),
                digits = 6,
                period = 30.seconds,
                epochSeconds = 0L,
                expected = "755224",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                secret = Secret(SHA1_SEED),
                digits = 6,
                period = 30.seconds,
                epochSeconds = 29L,
                expected = "755224",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                secret = Secret(SHA1_SEED),
                digits = 7,
                period = 30.seconds,
                epochSeconds = 1_234_567_890L,
                expected = "9005924",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA512,
                secret = Secret(SHA512_SEED),
                digits = 7,
                period = 15.seconds,
                epochSeconds = 59L,
                expected = "2628588",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                secret = Secret(SHA256_SEED),
                digits = 8,
                period = 90.seconds,
                epochSeconds = 2_000_000_000L,
                expected = "58698954",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                secret = Secret(SHA1_SEED),
                digits = 6,
                period = 60.seconds,
                epochSeconds = 59L,
                expected = "755224",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                secret = Secret(SHA1_SEED),
                digits = 8,
                period = 60.seconds,
                epochSeconds = 1_111_111_111L,
                expected = "19360094",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                secret = Secret(SHA256_SEED),
                digits = 6,
                period = 15.seconds,
                epochSeconds = 1_111_111_109L,
                expected = "878183",
            ),
            TestData(
                hashingAlgorithm = HashingAlgorithm.SHA512,
                secret = Secret(SHA512_SEED),
                digits = 6,
                period = 45.seconds,
                epochSeconds = 1_234_567_890L,
                expected = "877482",
            ),
        ).forEach { testData ->
            val config = TotpConfig(
                hashingAlgorithm = testData.hashingAlgorithm,
                digits = testData.digits,
                secret = testData.secret,
                period = testData.period,
            )
            val generator = createDynamicGraph<TotpGeneratorTestGraph>(
                TotpGeneratorTestGraph.FakeBindings(
                    currentTimeInstant = Instant.fromEpochSeconds(testData.epochSeconds),
                ),
            ).generator

            val actual = generator.generate(config)

            assertEquals(testData.expected, actual, "$config at ${testData.epochSeconds}")
        }
    }
}

@DependencyGraph(AppScope::class)
internal interface TotpGeneratorTestGraph {

    @Totp
    val generator: OtpGenerator<TotpConfig>

    @BindingContainer
    class FakeBindings(private val currentTimeInstant: Instant) {

        @Provides
        fun currentTimeInstant(): Instant = currentTimeInstant
    }
}
