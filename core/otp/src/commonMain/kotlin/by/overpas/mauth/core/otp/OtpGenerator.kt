package by.overpas.mauth.core.otp

fun interface OtpGenerator<in Config> {

    fun generate(config: Config): String
}
