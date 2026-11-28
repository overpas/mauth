package by.overpas.mauth.core.otp

fun interface OtpGenerator<in Config> {

    fun generate(config: Config): String
}

internal inline fun <reified C : OtpConfig> OtpGenerator<C>.asOtpGenerator():
    OtpGenerator<OtpConfig> =
    OtpGenerator { config ->
        check(config is C) { "$config does not match its generator" }
        generate(config)
    }
