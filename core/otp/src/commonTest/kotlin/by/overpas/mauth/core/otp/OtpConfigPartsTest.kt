package by.overpas.mauth.core.otp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class OtpConfigPartsTest {

    @Test
    fun `time based parts with no period change every thirty seconds`() {
        val sut = OtpConfigParts(
            type = OtpType.TOTP,
            hashingAlgorithm = HashingAlgorithm.SHA256,
            digits = 8,
            secret = Secret(byteArrayOf(1)),
            period = null,
            counter = 5L,
        )
        val expected = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA256,
            digits = 8,
            secret = Secret(byteArrayOf(1)),
            period = 30.seconds,
        )

        val actual = sut.toOtpConfig()

        assertEquals(expected, actual)
    }

    @Test
    fun `counter based parts with no counter start at zero`() {
        val sut = OtpConfigParts(
            type = OtpType.HOTP,
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret(byteArrayOf(1)),
            period = 60.seconds,
            counter = null,
        )
        val expected = HotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret(byteArrayOf(1)),
            counter = 0L,
        )

        val actual = sut.toOtpConfig()

        assertEquals(expected, actual)
    }
}
