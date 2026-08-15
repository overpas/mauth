package by.overpas.mauth.core.otp

import io.matthewnelson.encoding.base32.Base32
import io.matthewnelson.encoding.core.Decoder.Companion.decodeToByteArray
import io.matthewnelson.encoding.core.Encoder.Companion.encodeToString

fun String.base32DecodeNoPadding(): ByteArray =
    decodeToByteArray(
        Base32.Default.Builder {
            padEncoded(false)
        },
    )

fun ByteArray.base32EncodeNoPadding(): String =
    encodeToString(
        encoder = Base32.Default.Builder {
            padEncoded(false)
        },
    )
