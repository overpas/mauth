package by.overpas.mauth.core.otp

import by.overpas.mauth.core.kotlinx.text.percentEncoded
import dev.zacsweers.metro.Inject

@Inject
class OtpAuthUriEncoder {

    fun encode(
        name: String?,
        issuer: String?,
        config: OtpConfig,
    ): QrCodeText {
        val prefix = when (config) {
            is HotpConfig -> OTP_AUTH_HOTP_PREFIX
            is TotpConfig -> OTP_AUTH_TOTP_PREFIX
        }
        val encodedName = name.orEmpty().percentEncoded()
        val label = when {
            issuer != null -> "${issuer.percentEncoded()}:$encodedName"
            name != null && ':' in name -> ":$encodedName"
            else -> encodedName
        }
        val query = buildString {
            append("$OTP_AUTH_SECRET=").append(config.secret.bytes().base32EncodeNoPadding())
            if (issuer != null) {
                append("&$OTP_AUTH_ISSUER=").append(issuer.percentEncoded())
            }
            append("&$OTP_AUTH_ALGORITHM=").append(config.hashingAlgorithm.name)
            append("&$OTP_AUTH_DIGITS=").append(config.digits)
            when (config) {
                is HotpConfig -> append("&$OTP_AUTH_COUNTER=").append(config.counter)
                is TotpConfig -> append("&$OTP_AUTH_PERIOD=").append(config.period.inWholeSeconds)
            }
        }
        return QrCodeText("$prefix$label?$query")
    }
}
