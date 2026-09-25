package by.overpas.mauth

import by.overpas.mauth.core.otp.OtpConfig
import by.overpas.mauth.core.otp.RefreshingOtpGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeOtpGenerator(private val otp: String = "123456") : RefreshingOtpGenerator {

    override fun generate(config: OtpConfig): Flow<String> =
        flowOf(otp)
}
