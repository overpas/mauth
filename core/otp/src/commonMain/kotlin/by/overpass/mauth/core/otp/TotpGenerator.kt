package by.overpass.mauth.core.otp

import dev.zacsweers.metro.Inject
import kotlin.time.Instant

@Inject
class TotpGenerator(
    private val hOtpGenerator: HotpGenerator,
    private val currentTimeProvider: () -> Instant,
) {

    fun generate(config: TotpConfig): String {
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
