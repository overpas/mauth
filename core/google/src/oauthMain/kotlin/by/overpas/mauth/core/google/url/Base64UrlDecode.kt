package by.overpas.mauth.core.google.url

import kotlin.io.encoding.Base64

private val base64Url = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)

internal fun String.base64UrlDecode(): Result<String> =
    try {
        Result.success(base64Url.decode(this).decodeToString())
    } catch (e: IllegalArgumentException) {
        Result.failure(e)
    }
