package by.overpas.mauth.core.otp

import kotlin.time.Instant

internal class FakeCommonOtpGenerator(private val currentTimeProvider: () -> Instant) :
    CommonOtpGenerator {

    override fun generate(config: OtpConfig): String =
        "code-${currentTimeProvider().toEpochMilliseconds()}"
}
