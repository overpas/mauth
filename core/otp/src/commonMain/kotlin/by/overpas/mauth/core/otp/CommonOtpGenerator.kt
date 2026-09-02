package by.overpas.mauth.core.otp

import kotlin.reflect.KClass

interface CommonOtpGenerator {

    fun generate(config: OtpConfig): String
}

internal class DispatchingCommonOtpGenerator(
    private val generators: Map<KClass<*>, OtpGenerator<OtpConfig>>,
) : CommonOtpGenerator {

    override fun generate(config: OtpConfig): String =
        generators.getValue(config::class)
            .generate(config)
}
