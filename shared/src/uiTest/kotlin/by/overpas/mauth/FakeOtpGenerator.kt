package by.overpas.mauth

import by.overpas.mauth.core.otp.CommonOtpGenerator
import by.overpas.mauth.core.otp.OtpConfig

class FakeOtpGenerator(private val otp: String = "123456") : CommonOtpGenerator {

    override fun generate(config: OtpConfig): String =
        otp
}
