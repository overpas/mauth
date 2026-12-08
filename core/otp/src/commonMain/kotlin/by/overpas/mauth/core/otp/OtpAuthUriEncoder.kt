package by.overpas.mauth.core.otp

import by.overpas.mauth.core.kotlinx.text.percentEncoded
import by.overpas.mauth.core.otp.migration.TransferCodeText
import dev.zacsweers.metro.Inject

@Inject
class OtpAuthUriEncoder {

    fun encode(
        name: String?,
        issuer: String?,
        config: OtpConfig,
    ): TransferCodeText {
        val type = when (config) {
            is HotpConfig -> "hotp"
            is TotpConfig -> "totp"
        }
        val label = if (issuer == null) {
            name.orEmpty().percentEncoded()
        } else {
            "${issuer.percentEncoded()}:${name.orEmpty().percentEncoded()}"
        }
        val query = buildString {
            append("secret=").append(config.secret.bytes().base32EncodeNoPadding())
            if (issuer != null) {
                append("&issuer=").append(issuer.percentEncoded())
            }
            append("&algorithm=").append(config.hashingAlgorithm.name)
            append("&digits=").append(config.digits)
            when (config) {
                is HotpConfig -> append("&counter=").append(config.counter)
                is TotpConfig -> append("&period=").append(config.period.inWholeSeconds)
            }
        }
        return TransferCodeText("otpauth://$type/$label?$query")
    }
}
