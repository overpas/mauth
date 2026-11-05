package by.overpas.mauth.core.otp

import io.matthewnelson.encoding.core.EncodingException

internal fun String?.toSecret(): Result<Secret> {
    val normalized = orEmpty().filterNot { it.isWhitespace() || it == '=' }.uppercase()
    return if (normalized.isEmpty()) {
        Result.failure(EncodingException("The secret is empty"))
    } else {
        try {
            Result.success(Secret(normalized.base32DecodeNoPadding()))
        } catch (e: EncodingException) {
            Result.failure(e)
        }
    }
}
