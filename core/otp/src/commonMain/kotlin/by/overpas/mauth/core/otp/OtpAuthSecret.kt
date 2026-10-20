package by.overpas.mauth.core.otp

import io.matthewnelson.encoding.core.EncodingException

internal fun String?.toSecret(): Secret? {
    val normalized = orEmpty().filterNot { it.isWhitespace() || it == '=' }.uppercase()
    return if (normalized.isEmpty()) {
        null
    } else {
        try {
            Secret(normalized.base32DecodeNoPadding())
        } catch (_: EncodingException) {
            null
        }
    }
}
