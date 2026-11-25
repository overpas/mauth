package by.overpas.mauth.core.otp

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val DEFAULT_COUNTER = 0L
private val DEFAULT_PERIOD = 30.seconds
private val DIGITS_RANGE = 1..10

data class OtpConfigParts(
    val type: OtpType,
    val hashingAlgorithm: HashingAlgorithm,
    val digits: Int,
    val secret: Secret,
    val period: Duration?,
    val counter: Long?,
)

fun OtpConfigParts.toOtpConfig(): Result<OtpConfig> =
    if (isInRange()) {
        Result.success(
            when (type) {
                OtpType.TOTP -> TotpConfig(
                    hashingAlgorithm = hashingAlgorithm,
                    digits = digits,
                    secret = secret,
                    period = period ?: DEFAULT_PERIOD,
                )

                OtpType.HOTP -> HotpConfig(
                    hashingAlgorithm = hashingAlgorithm,
                    digits = digits,
                    secret = secret,
                    counter = counter ?: DEFAULT_COUNTER,
                )
            },
        )
    } else {
        Result.failure(IllegalArgumentException("The code parameters are out of range"))
    }

private fun OtpConfigParts.isInRange(): Boolean =
    digits in DIGITS_RANGE &&
        (period == null || period.isPositive()) &&
        (counter == null || counter >= 0L)
