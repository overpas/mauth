package by.overpas.mauth.core.otp

import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class CommonOtpGeneratorTest {

    private val hotpConfig = HotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA1,
        digits = 6,
        secret = Secret("secret".encodeToByteArray()),
        counter = 42L,
    )
    private val totpConfig = TotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA1,
        digits = 6,
        secret = Secret("secret".encodeToByteArray()),
        period = 30.seconds,
    )

    private val generators = mapOf<KClass<*>, OtpGenerator<OtpConfig>>(
        HotpConfig::class to OtpGenerator { "counter-based" },
        TotpConfig::class to OtpGenerator { "time-based" },
    )
    private val generator = DispatchingCommonOtpGenerator(generators)

    @Test
    fun `counter based config reaches its own generator`() {
        assertEquals("counter-based", generator.generate(hotpConfig))
    }

    @Test
    fun `time based config reaches its own generator`() {
        assertEquals("time-based", generator.generate(totpConfig))
    }

    @Test
    fun `an unregistered config fails and names it`() {
        val empty = DispatchingCommonOtpGenerator(emptyMap())

        val error = assertFailsWith<NoSuchElementException> {
            empty.generate(hotpConfig)
        }

        assertTrue(error.message.orEmpty().contains("HotpConfig"))
    }
}
