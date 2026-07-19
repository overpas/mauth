package by.overpass.mauth.core.otp

interface OtpGenerator<in Config> {

    fun generate(config: Config): String
}
