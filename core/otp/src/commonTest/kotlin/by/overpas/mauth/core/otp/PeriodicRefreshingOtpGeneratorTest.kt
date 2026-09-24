package by.overpas.mauth.core.otp

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
internal class PeriodicRefreshingOtpGeneratorTest {

    private val secret = Secret("Hello, world!".encodeToByteArray())

    @Test
    fun `a time based code is regenerated on every period boundary`() =
        runTest {
            val currentTimeProvider = { Instant.fromEpochMilliseconds(7_000L + testScheduler.currentTime) }
            val sut = PeriodicRefreshingOtpGenerator(
                otpGenerator = FakeCommonOtpGenerator(currentTimeProvider),
                currentTimeProvider = currentTimeProvider,
            )
            val config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                period = 30.seconds,
            )
            val expected = listOf("code-7000", "code-30000", "code-60000")

            val actual = sut.generate(config)
                .take(3)
                .toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `the period of the config is honoured`() =
        runTest {
            val currentTimeProvider = { Instant.fromEpochMilliseconds(10_000L + testScheduler.currentTime) }
            val sut = PeriodicRefreshingOtpGenerator(
                otpGenerator = FakeCommonOtpGenerator(currentTimeProvider),
                currentTimeProvider = currentTimeProvider,
            )
            val config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                period = 45.seconds,
            )
            val expected = listOf("code-10000", "code-45000", "code-90000")

            val actual = sut.generate(config)
                .take(3)
                .toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `a counter based code is generated once`() =
        runTest {
            val currentTimeProvider = { Instant.fromEpochMilliseconds(testScheduler.currentTime) }
            val sut = PeriodicRefreshingOtpGenerator(
                otpGenerator = FakeCommonOtpGenerator(currentTimeProvider),
                currentTimeProvider = currentTimeProvider,
            )
            val config = HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                counter = 42L,
            )
            val expected = listOf("code-0")

            val actual = sut.generate(config)
                .toList()

            assertEquals(expected, actual)
        }
}
