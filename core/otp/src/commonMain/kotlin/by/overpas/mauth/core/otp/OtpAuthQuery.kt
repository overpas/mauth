package by.overpas.mauth.core.otp

import by.overpas.mauth.core.kotlinx.text.percentDecoded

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
