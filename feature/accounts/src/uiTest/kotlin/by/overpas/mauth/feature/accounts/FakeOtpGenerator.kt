package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.otp.GeneratedOtp
import by.overpas.mauth.core.otp.OtpConfig
import by.overpas.mauth.core.otp.RefreshingOtpGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeOtpGenerator(
    private val otps: Map<OtpConfig, GeneratedOtp> = emptyMap(),
    private val fallback: GeneratedOtp = GeneratedOtp(code = "123456", secondsLeft = null),
) : RefreshingOtpGenerator {

    override fun generate(config: OtpConfig): Flow<GeneratedOtp> =
        flowOf(otps[config] ?: fallback)
}
