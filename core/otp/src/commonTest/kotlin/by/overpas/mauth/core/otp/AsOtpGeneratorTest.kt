package by.overpas.mauth.core.otp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.seconds

internal class AsOtpGeneratorTest {

    @Test
    fun `a matching config reaches the typed generator`() {
        val sut = OtpGenerator<HotpConfig> { config -> "code-${config.counter}" }.asOtpGenerator()
        val config = HotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA256,
            digits = 8,
            secret = Secret(byteArrayOf(1, 2, 3)),
            counter = 42L,
        )

        val actual = sut.generate(config)

        assertEquals("code-42", actual)
    }

    @Test
    fun `a config of another type fails`() {
        val sut = OtpGenerator<HotpConfig> { "11111111" }.asOtpGenerator()
        val config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA512,
            digits = 6,
            secret = Secret(byteArrayOf(1, 2, 3)),
            period = 30.seconds,
        )

        val actual = runCatching { sut.generate(config) }.exceptionOrNull()

        assertIs<IllegalStateException>(actual)
    }
}
