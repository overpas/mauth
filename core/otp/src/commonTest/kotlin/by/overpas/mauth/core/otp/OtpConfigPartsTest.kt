package by.overpas.mauth.core.otp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration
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
        val expected = Result.success(
            TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                digits = 8,
                secret = Secret(byteArrayOf(1)),
                period = 30.seconds,
            ),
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
        val expected = Result.success(
            HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = Secret(byteArrayOf(1)),
                counter = 0L,
            ),
        )

        val actual = sut.toOtpConfig()

        assertEquals(expected, actual)
    }

    @Test
    fun `parts with no digits are not a code`() {
        val sut = OtpConfigParts(
            type = OtpType.TOTP,
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 0,
            secret = Secret(byteArrayOf(1)),
            period = 30.seconds,
            counter = null,
        )

        val isValid = sut.toOtpConfig().isSuccess

        assertFalse(isValid)
    }

    @Test
    fun `parts with one digit are a code`() {
        val sut = OtpConfigParts(
            type = OtpType.TOTP,
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 1,
            secret = Secret(byteArrayOf(1)),
            period = 30.seconds,
            counter = null,
        )

        val isValid = sut.toOtpConfig().isSuccess

        assertTrue(isValid)
    }

    @Test
    fun `parts with ten digits are a code`() {
        val sut = OtpConfigParts(
            type = OtpType.TOTP,
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 10,
            secret = Secret(byteArrayOf(1)),
            period = 30.seconds,
            counter = null,
        )

        val isValid = sut.toOtpConfig().isSuccess

        assertTrue(isValid)
    }

    @Test
    fun `parts with eleven digits are not a code`() {
        val sut = OtpConfigParts(
            type = OtpType.TOTP,
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 11,
            secret = Secret(byteArrayOf(1)),
            period = 30.seconds,
            counter = null,
        )

        val isValid = sut.toOtpConfig().isSuccess

        assertFalse(isValid)
    }

    @Test
    fun `time based parts with an empty period are not a code`() {
        val sut = OtpConfigParts(
            type = OtpType.TOTP,
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret(byteArrayOf(1)),
            period = Duration.ZERO,
            counter = null,
        )

        val isValid = sut.toOtpConfig().isSuccess

        assertFalse(isValid)
    }

    @Test
    fun `time based parts with a negative period are not a code`() {
        val sut = OtpConfigParts(
            type = OtpType.TOTP,
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret(byteArrayOf(1)),
            period = (-30).seconds,
            counter = null,
        )

        val isValid = sut.toOtpConfig().isSuccess

        assertFalse(isValid)
    }

    @Test
    fun `counter based parts with a negative counter are not a code`() {
        val sut = OtpConfigParts(
            type = OtpType.HOTP,
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret(byteArrayOf(1)),
            period = null,
            counter = -1L,
        )

        val isValid = sut.toOtpConfig().isSuccess

        assertFalse(isValid)
    }
}
