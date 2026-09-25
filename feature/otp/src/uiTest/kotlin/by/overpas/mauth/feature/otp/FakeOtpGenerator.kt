package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.otp.OtpConfig
import by.overpas.mauth.core.otp.RefreshingOtpGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeOtpGenerator(
    private val otp: String = "123456",
    private val otps: Map<OtpConfig, String> = emptyMap(),
) : RefreshingOtpGenerator {

    override fun generate(config: OtpConfig): Flow<String> =
        flowOf(otps[config] ?: otp)
}
