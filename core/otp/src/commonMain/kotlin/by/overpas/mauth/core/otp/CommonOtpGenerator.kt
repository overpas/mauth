package by.overpas.mauth.core.otp

interface CommonOtpGenerator {

    fun generate(config: OtpConfig): String
}

internal class DispatchingCommonOtpGenerator(
    private val hotpGenerator: OtpGenerator<HotpConfig>,
    private val totpGenerator: OtpGenerator<TotpConfig>,
) : CommonOtpGenerator {

    override fun generate(config: OtpConfig): String =
        when (config) {
            is HotpConfig -> hotpGenerator.generate(config)
            is TotpConfig -> totpGenerator.generate(config)
        }
}
