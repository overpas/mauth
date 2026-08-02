package by.overpas.mauth.core.otp

import by.overpas.mauth.core.otp.di.Hotp
import kotlin.time.Instant

internal class TotpGenerator(
    @Hotp private val hOtpGenerator: OtpGenerator<HotpConfig>,
    private val currentTimeProvider: () -> Instant,
) : OtpGenerator<TotpConfig> {

    override fun generate(config: TotpConfig): String {
        return hOtpGenerator.generate(
            HotpConfig(
                hashingAlgorithm = config.hashingAlgorithm,
                digits = config.digits,
                key = config.key,
                counter = currentTimeProvider().toEpochMilliseconds() / config.period.inWholeMilliseconds
            )
        )
    }
}
