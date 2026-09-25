package by.overpas.mauth.core.otp

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlin.time.Instant

fun interface RefreshingOtpGenerator {

    fun generate(config: OtpConfig): Flow<String>
}

internal class PeriodicRefreshingOtpGenerator(
    private val otpGenerator: CommonOtpGenerator,
    private val currentTimeProvider: () -> Instant,
) : RefreshingOtpGenerator {

    override fun generate(config: OtpConfig): Flow<String> =
        when (config) {
            is TotpConfig -> periodic(config)
            is HotpConfig -> flowOf(otpGenerator.generate(config))
        }

    private fun periodic(config: TotpConfig): Flow<String> =
        flow {
            val periodMillis = config.period.inWholeMilliseconds
            check(periodMillis > 0) { "A TOTP period must be positive, but was ${config.period}" }
            while (true) {
                emit(otpGenerator.generate(config))
                val nowMillis = currentTimeProvider().toEpochMilliseconds()
                delay(periodMillis - nowMillis.mod(periodMillis))
            }
        }
}
