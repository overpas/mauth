package by.overpas.mauth.core.otp

import by.overpas.mauth.core.otp.di.Hotp
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraph
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@DependencyGraph(AppScope::class)
internal interface HotpGeneratorTestGraph {

    fun inject(test: HotpGeneratorTest)
}

internal class HotpGeneratorTest {

    @Hotp
    @Inject
    private lateinit var sut: OtpGenerator<HotpConfig>

    @BeforeTest
    fun setup() {
        createGraph<HotpGeneratorTestGraph>()
            .inject(this)
    }

    @Test
    fun `hotp generated`() =
        runTest {
            listOf(
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("Hello, world!".encodeToByteArray()),
                    counter = 42L,
                ) to "439256",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("12345678901234567890".encodeToByteArray()),
                    counter = 0L,
                ) to "755224",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("12345678901234567890".encodeToByteArray()),
                    counter = 1L,
                ) to "287082",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("12345678901234567890".encodeToByteArray()),
                    counter = 2L,
                ) to "359152",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("12345678901234567890".encodeToByteArray()),
                    counter = 3L,
                ) to "969429",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("12345678901234567890".encodeToByteArray()),
                    counter = 4L,
                ) to "338314",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("12345678901234567890".encodeToByteArray()),
                    counter = 5L,
                ) to "254676",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("12345678901234567890".encodeToByteArray()),
                    counter = 6L,
                ) to "287922",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("12345678901234567890".encodeToByteArray()),
                    counter = 7L,
                ) to "162583",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("12345678901234567890".encodeToByteArray()),
                    counter = 8L,
                ) to "399871",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("12345678901234567890".encodeToByteArray()),
                    counter = 9L,
                ) to "520489",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 8,
                    secret = Secret("12345678901234567890".encodeToByteArray()),
                    counter = 1L,
                ) to "94287082",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA256,
                    digits = 8,
                    secret = Secret("12345678901234567890123456789012".encodeToByteArray()),
                    counter = 1L,
                ) to "46119246",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA256,
                    digits = 8,
                    secret = Secret("12345678901234567890123456789012".encodeToByteArray()),
                    counter = 41_152_263L,
                ) to "91819424",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA512,
                    digits = 8,
                    secret = Secret(
                        "1234567890123456789012345678901234567890123456789012345678901234".encodeToByteArray(),
                    ),
                    counter = 1L,
                ) to "90693936",
                HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA512,
                    digits = 8,
                    secret = Secret(
                        "1234567890123456789012345678901234567890123456789012345678901234".encodeToByteArray(),
                    ),
                    counter = 41_152_263L,
                ) to "93441116",
            ).forEach { (config, expected) ->
                val actual = sut.generate(config)

                assertEquals(expected, actual)
            }
        }
}
