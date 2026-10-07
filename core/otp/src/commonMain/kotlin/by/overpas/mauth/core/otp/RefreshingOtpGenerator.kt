package by.overpas.mauth.core.otp

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlin.time.Duration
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
            is TotpConfig -> periodic(config.period) { otpGenerator.generate(config) }
            is HotpConfig -> flowOf(otpGenerator.generate(config))
        }

    private fun periodic(
        period: Duration,
        code: () -> String,
    ): Flow<String> =
        flow {
            val periodMillis = period.inWholeMilliseconds
            check(periodMillis > 0) { "A TOTP period must be positive, but was $period" }
            while (true) {
                emit(code())
                val nowMillis = currentTimeProvider().toEpochMilliseconds()
                delay(periodMillis - nowMillis.mod(periodMillis))
            }
        }
}
