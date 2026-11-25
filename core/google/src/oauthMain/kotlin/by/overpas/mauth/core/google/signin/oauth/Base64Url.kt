package by.overpas.mauth.core.google.signin.oauth

import kotlin.io.encoding.Base64

private val base64Url = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)

internal fun ByteArray.base64UrlEncode(): String =
    base64Url.encode(this)

internal fun String.base64UrlDecode(): Result<String> =
    try {
        Result.success(base64Url.decode(this).decodeToString())
    } catch (e: IllegalArgumentException) {
        Result.failure(e)
    }
