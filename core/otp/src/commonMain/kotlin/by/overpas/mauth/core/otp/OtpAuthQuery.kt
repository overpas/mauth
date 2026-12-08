package by.overpas.mauth.core.otp

import by.overpas.mauth.core.kotlinx.text.percentDecoded

internal const val OTP_AUTH_TOTP_PREFIX = "otpauth://totp/"
internal const val OTP_AUTH_HOTP_PREFIX = "otpauth://hotp/"
internal const val OTP_AUTH_SECRET = "secret"
internal const val OTP_AUTH_ISSUER = "issuer"
internal const val OTP_AUTH_ALGORITHM = "algorithm"
internal const val OTP_AUTH_DIGITS = "digits"
internal const val OTP_AUTH_PERIOD = "period"
internal const val OTP_AUTH_COUNTER = "counter"

internal fun String.toOtpAuthParams(): Map<String, String> {
    val params = mutableMapOf<String, String>()
    split('&').forEach { pair ->
        val key = pair.substringBefore('=').percentDecoded(plusAsSpace = true).trim().lowercase()
        if (key.isNotEmpty() && key !in params) {
            params[key] = pair.substringAfter('=', missingDelimiterValue = "")
                .percentDecoded(plusAsSpace = true)
        }
    }
    return params
}
