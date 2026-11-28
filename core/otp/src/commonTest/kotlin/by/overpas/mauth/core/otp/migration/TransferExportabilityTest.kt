package by.overpas.mauth.core.otp.migration

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class TransferExportabilityTest {

    private val secret = Secret("Hello!".encodeToByteArray())
    private val sut = GoogleMigrationEncoder(batchIdSource = { 1 })

    @Test
    fun `totp with 30 seconds and 6 digits is exportable`() {
        val config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = secret,
            period = 30.seconds,
        )

        val isExportable = sut.isExportable(config)

        assertTrue(isExportable)
    }

    @Test
    fun `totp with 30 seconds and 8 digits is exportable`() {
        val config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA256,
            digits = 8,
            secret = secret,
            period = 30.seconds,
        )

        val isExportable = sut.isExportable(config)

        assertTrue(isExportable)
    }

    @Test
    fun `totp with 60 seconds is not exportable`() {
        val config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = secret,
            period = 60.seconds,
        )

        val isExportable = sut.isExportable(config)

        assertFalse(isExportable)
    }

    @Test
    fun `totp with 7 digits is not exportable`() {
        val config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 7,
            secret = secret,
            period = 30.seconds,
        )

        val isExportable = sut.isExportable(config)

        assertFalse(isExportable)
    }

    @Test
    fun `hotp with 6 digits is exportable`() {
        val config = HotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = secret,
            counter = 3L,
        )

        val isExportable = sut.isExportable(config)

        assertTrue(isExportable)
    }

    @Test
    fun `hotp with 7 digits is not exportable`() {
        val config = HotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 7,
            secret = secret,
            counter = 3L,
        )

        val isExportable = sut.isExportable(config)

        assertFalse(isExportable)
    }
}
