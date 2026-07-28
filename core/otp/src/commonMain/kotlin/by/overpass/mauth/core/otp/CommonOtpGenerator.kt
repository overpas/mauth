package by.overpass.mauth.core.otp

interface CommonOtpGenerator {

    fun generate(config: OtpConfig): String
}

internal class DispatchingCommonOtpGenerator(
    private val hOtpGenerator: OtpGenerator<HotpConfig>,
    private val tOtpGenerator: OtpGenerator<TotpConfig>,
) : CommonOtpGenerator {

    override fun generate(config: OtpConfig): String =
        when (config) {
            is HotpConfig -> hOtpGenerator.generate(config)
            is TotpConfig -> tOtpGenerator.generate(config)
        }
}
