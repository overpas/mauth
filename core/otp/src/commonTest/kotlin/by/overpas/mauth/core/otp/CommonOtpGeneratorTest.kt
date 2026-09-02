package by.overpas.mauth.core.otp

import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.seconds

internal class CommonOtpGeneratorTest {

    @Test
    fun `a counter based config reaches the counter based generator`() {
        val generator = DispatchingCommonOtpGenerator(
            mapOf<KClass<*>, OtpGenerator<OtpConfig>>(
                HotpConfig::class to OtpGenerator { "11111111" },
                TotpConfig::class to OtpGenerator { "222222" },
            ),
        )
        val config = HotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA256,
            digits = 8,
            secret = Secret(byteArrayOf(1, 2, 3)),
            counter = 42L,
        )

        val actual = generator.generate(config)

        assertEquals("11111111", actual)
    }

    @Test
    fun `a time based config reaches the time based generator`() {
        val generator = DispatchingCommonOtpGenerator(
            mapOf<KClass<*>, OtpGenerator<OtpConfig>>(
                HotpConfig::class to OtpGenerator { "11111111" },
                TotpConfig::class to OtpGenerator { "222222" },
            ),
        )
        val config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA512,
            digits = 6,
            secret = Secret(byteArrayOf(1, 2, 3)),
            period = 30.seconds,
        )

        val actual = generator.generate(config)

        assertEquals("222222", actual)
    }

    @Test
    fun `an unregistered config fails`() {
        val generator = DispatchingCommonOtpGenerator(emptyMap())
        val config = HotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA256,
            digits = 8,
            secret = Secret(byteArrayOf(1, 2, 3)),
            counter = 42L,
        )

        assertFailsWith<IllegalStateException> {
            generator.generate(config)
        }
    }
}
