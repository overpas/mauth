package by.overpas.mauth.core.otp

import by.overpas.mauth.core.otp.di.Hotp
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Instant

@Inject
@SingleIn(AppScope::class)
internal class TotpGenerator(
    @Hotp private val hotpGenerator: OtpGenerator<HotpConfig>,
    private val currentTimeProvider: () -> Instant,
) : OtpGenerator<TotpConfig> {

    override fun generate(config: TotpConfig): String =
        hotpGenerator.generate(
            HotpConfig(
                hashingAlgorithm = config.hashingAlgorithm,
                digits = config.digits,
                secret = config.secret,
                counter = currentTimeProvider().toEpochMilliseconds() /
                    config.period.inWholeMilliseconds,
            ),
        )
}
