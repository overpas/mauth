package by.overpass.mauth.core.otp

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class HotpGeneratorTest {

    private val generator = HotpGenerator()

    @Test
    fun testHotpGenerated() = runTest {
        listOf(
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                key = "Hello, world!".encodeToByteArray(),
                counter = 42L,
            ) to "439256",
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                key = "12345678901234567890".encodeToByteArray(),
                counter = 0L,
            ) to "755224",
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                key = "12345678901234567890".encodeToByteArray(),
                counter = 1L,
            ) to "287082",
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                key = "12345678901234567890".encodeToByteArray(),
                counter = 2L,
            ) to "359152",
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                key = "12345678901234567890".encodeToByteArray(),
                counter = 3L,
            ) to "969429",
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                key = "12345678901234567890".encodeToByteArray(),
                counter = 4L,
            ) to "338314",
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                key = "12345678901234567890".encodeToByteArray(),
                counter = 5L,
            ) to "254676",
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                key = "12345678901234567890".encodeToByteArray(),
                counter = 6L,
            ) to "287922",
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                key = "12345678901234567890".encodeToByteArray(),
                counter = 7L,
            ) to "162583",
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                key = "12345678901234567890".encodeToByteArray(),
                counter = 8L,
            ) to "399871",
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                key = "12345678901234567890".encodeToByteArray(),
                counter = 9L,
            ) to "520489",
            // RFC 6238 Appendix B vectors (TOTP is HOTP with counter = time-step T).
            // SHA1 with 8 digits (same key/counter as the "287082" 6-digit case above).
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 8,
                key = "12345678901234567890".encodeToByteArray(),
                counter = 1L,
            ) to "94287082",
            // SHA256 with 8 digits, T = 1.
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                digits = 8,
                key = "12345678901234567890123456789012".encodeToByteArray(),
                counter = 1L,
            ) to "46119246",
            // SHA256 with 8 digits, T = 0x0273EF07 (time 1234567890, step 30).
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                digits = 8,
                key = "12345678901234567890123456789012".encodeToByteArray(),
                counter = 41152263L,
            ) to "91819424",
            // SHA512 with 8 digits, T = 1.
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA512,
                digits = 8,
                key = "1234567890123456789012345678901234567890123456789012345678901234".encodeToByteArray(),
                counter = 1L,
            ) to "90693936",
            // SHA512 with 8 digits, T = 0x0273EF07 (time 1234567890, step 30).
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA512,
                digits = 8,
                key = "1234567890123456789012345678901234567890123456789012345678901234".encodeToByteArray(),
                counter = 41152263L,
            ) to "93441116",
        ).forEach { (config, expected) ->
            val actual = generator.generate(config)

            assertEquals(expected, actual)
        }
    }
}
