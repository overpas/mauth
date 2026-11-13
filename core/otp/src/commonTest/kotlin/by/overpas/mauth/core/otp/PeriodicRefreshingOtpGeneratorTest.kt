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
    fun `a time based code reports the whole seconds left in its period`() =
        runTest {
            val currentTimeProvider = {
                Instant.fromEpochMilliseconds(
                    12_300L + testScheduler.currentTime,
                )
            }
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
            val expected = listOf(
                GeneratedOtp(code = "code-12300", secondsLeft = 18),
                GeneratedOtp(code = "code-12300", secondsLeft = 17),
                GeneratedOtp(code = "code-12300", secondsLeft = 16),
            )

            val actual = sut.generate(config)
                .take(3)
                .toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `a time based code is regenerated on a period boundary with the full period left`() =
        runTest {
            val currentTimeProvider = {
                Instant.fromEpochMilliseconds(
                    28_000L + testScheduler.currentTime,
                )
            }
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
            val expected = listOf(
                GeneratedOtp(code = "code-28000", secondsLeft = 2),
                GeneratedOtp(code = "code-28000", secondsLeft = 1),
                GeneratedOtp(code = "code-30000", secondsLeft = 30),
            )

            val actual = sut.generate(config)
                .take(3)
                .toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `the period of the config is honoured`() =
        runTest {
            val currentTimeProvider = {
                Instant.fromEpochMilliseconds(
                    44_000L + testScheduler.currentTime,
                )
            }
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
            val expected = listOf(
                GeneratedOtp(code = "code-44000", secondsLeft = 1),
                GeneratedOtp(code = "code-45000", secondsLeft = 45),
            )

            val actual = sut.generate(config)
                .take(2)
                .toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `a counter based code is generated once without a countdown`() =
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
            val expected = listOf(GeneratedOtp(code = "code-0", secondsLeft = null))

            val actual = sut.generate(config)
                .toList()

            assertEquals(expected, actual)
        }
}
