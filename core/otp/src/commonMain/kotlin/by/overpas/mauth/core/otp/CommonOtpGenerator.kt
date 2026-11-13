package by.overpas.mauth.core.otp

import kotlin.reflect.KClass

interface CommonOtpGenerator {

    fun generate(config: OtpConfig): String
}

internal class DispatchingCommonOtpGenerator(
    private val generators: Map<KClass<*>, OtpGenerator<OtpConfig>>,
) : CommonOtpGenerator {

    override fun generate(config: OtpConfig): String {
        val generator = generators[config::class]
            ?: error("No OTP generator registered for $config")
        return generator.generate(config)
    }
}
