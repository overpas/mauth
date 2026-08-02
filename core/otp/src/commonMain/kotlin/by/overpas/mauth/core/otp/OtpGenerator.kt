package by.overpas.mauth.core.otp

interface OtpGenerator<in Config> {

    fun generate(config: Config): String
}
