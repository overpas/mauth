package by.overpas.mauth.core.otp

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.runningFold
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

private const val MILLIS_PER_SECOND = 1000L

fun interface RefreshingOtpGenerator {

    fun generate(config: OtpConfig): Flow<GeneratedOtp>
}

@Inject
@SingleIn(AppScope::class)
internal class PeriodicRefreshingOtpGenerator(
    private val otpGenerator: CommonOtpGenerator,
    private val currentTimeProvider: () -> Instant,
) : RefreshingOtpGenerator {

    override fun generate(config: OtpConfig): Flow<GeneratedOtp> =
        when (config) {
            is TotpConfig -> periodic(config.period) { otpGenerator.generate(config) }

            is HotpConfig -> flowOf(
                GeneratedOtp(code = otpGenerator.generate(config), secondsLeft = null),
            )
        }

    private fun periodic(
        period: Duration,
        code: () -> String,
    ): Flow<GeneratedOtp> {
        val periodMillis = period.inWholeMilliseconds
        return flow {
            check(periodMillis > 0) { "A TOTP period must be positive, but was $period" }
            while (true) {
                val nowMillis = currentTimeProvider().toEpochMilliseconds()
                emit(nowMillis)
                delay((MILLIS_PER_SECOND - nowMillis.mod(MILLIS_PER_SECOND)).milliseconds)
            }
        }
            .runningFold<Long, Tick?>(null) { previous, nowMillis ->
                val window = nowMillis.floorDiv(periodMillis)
                val remainingMillis = periodMillis - nowMillis.mod(periodMillis)
                val secondsLeft = (remainingMillis + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND
                Tick(
                    window = window,
                    code = previous?.takeIf { it.window == window }?.code ?: code(),
                    secondsLeft = secondsLeft.toInt(),
                )
            }
            .filterNotNull()
            .map { tick -> GeneratedOtp(code = tick.code, secondsLeft = tick.secondsLeft) }
    }
}
