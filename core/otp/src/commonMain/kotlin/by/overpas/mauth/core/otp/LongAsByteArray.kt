package by.overpas.mauth.core.otp

internal fun Long.asByteArray(): ByteArray =
    byteArrayOf(
        (this shr 56 and 0xff).toByte(),
        (this shr 48 and 0xff).toByte(),
        (this shr 40 and 0xff).toByte(),
        (this shr 32 and 0xff).toByte(),
        (this shr 24 and 0xff).toByte(),
        (this shr 16 and 0xff).toByte(),
        (this shr 8 and 0xff).toByte(),
        (this shr 0 and 0xff).toByte(),
    )
