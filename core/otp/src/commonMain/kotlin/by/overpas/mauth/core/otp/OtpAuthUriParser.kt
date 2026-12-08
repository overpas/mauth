package by.overpas.mauth.core.otp

import by.overpas.mauth.core.kotlinx.text.percentDecoded
import dev.zacsweers.metro.Inject

@Inject
class OtpAuthUriParser {

    private val totpPrefix = "otpauth://totp/"
    private val hotpPrefix = "otpauth://hotp/"

    fun parse(text: String): OtpAuthUriResult {
        val trimmed = text.trim()
        val type = when {
            trimmed.startsWith(totpPrefix, ignoreCase = true) -> OtpType.TOTP
            trimmed.startsWith(hotpPrefix, ignoreCase = true) -> OtpType.HOTP
            else -> null
        }
        val body = trimmed.drop(totpPrefix.length).substringBefore('#')
        val label = body.substringBefore('?').percentDecoded(plusAsSpace = false).trim()
        val params = body.substringAfter('?', missingDelimiterValue = "").toOtpAuthParams()
        val issuerParam = params["issuer"].orEmpty().trim().ifEmpty { null }
        val name = if (issuerParam != null && label.startsWith("$issuerParam:")) {
            label.removePrefix("$issuerParam:")
        } else {
            label.substringAfter(':')
        }.trim().ifEmpty { null }
        val issuer = issuerParam
            ?: label.substringBefore(':', missingDelimiterValue = "").trim().ifEmpty { null }
        val config = type?.let(params::toOtpConfig)
        return if (config != null && (name != null || issuer != null)) {
            OtpAuthUriResult.Account(name = name, issuer = issuer, config = config)
        } else {
            OtpAuthUriResult.NotAnAccount
        }
    }
}
