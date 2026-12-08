package by.overpas.mauth.core.otp

import kotlin.time.Duration.Companion.seconds

private const val DEFAULT_DIGITS = 6L
private const val DEFAULT_PERIOD_SECONDS = 30L
private const val DEFAULT_COUNTER = 0L
private const val MAX_PERIOD_SECONDS = 3600L
private const val MAX_COUNTER = 2_147_483_647L
private val DIGITS_RANGE = 5L..9L

internal fun Map<String, String>.toOtpConfig(type: OtpType): OtpConfig? {
    val secret = get(OTP_AUTH_SECRET).toSecret().getOrNull()
    val algorithm = get(OTP_AUTH_ALGORITHM).toHashingAlgorithm()
    val digits = get(
        OTP_AUTH_DIGITS,
    ).toBoundedNumber(default = DEFAULT_DIGITS, range = DIGITS_RANGE)
    return if (secret != null && algorithm != null && digits != null) {
        when (type) {
            OtpType.TOTP -> get(OTP_AUTH_PERIOD)
                .toBoundedNumber(default = DEFAULT_PERIOD_SECONDS, range = 1L..MAX_PERIOD_SECONDS)
                ?.let { period ->
                    TotpConfig(
                        hashingAlgorithm = algorithm,
                        digits = digits.toInt(),
                        secret = secret,
                        period = period.seconds,
                    )
                }

            OtpType.HOTP -> get(OTP_AUTH_COUNTER)
                .toBoundedNumber(default = DEFAULT_COUNTER, range = 0L..MAX_COUNTER)
                ?.let { counter ->
                    HotpConfig(
                        hashingAlgorithm = algorithm,
                        digits = digits.toInt(),
                        secret = secret,
                        counter = counter,
                    )
                }
        }
    } else {
        null
    }
}
