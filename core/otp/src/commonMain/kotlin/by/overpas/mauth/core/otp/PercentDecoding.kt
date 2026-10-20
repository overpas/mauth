package by.overpas.mauth.core.otp

private const val PERCENT_SEQUENCE_LENGTH = 3
private const val HEX_RADIX = 16

internal fun String.percentDecoded(plusAsSpace: Boolean): String {
    val result = StringBuilder(length)
    val pending = ArrayList<Byte>()
    var index = 0
    while (index < length) {
        val hex = hexAt(index)
        if (hex != null) {
            pending.add(hex.toByte())
            index += PERCENT_SEQUENCE_LENGTH
        } else {
            if (pending.isNotEmpty()) {
                result.append(pending.toByteArray().decodeToString())
                pending.clear()
            }
            result.append(if (this[index] == '+' && plusAsSpace) ' ' else this[index])
            index++
        }
    }
    if (pending.isNotEmpty()) {
        result.append(pending.toByteArray().decodeToString())
    }
    return result.toString()
}

private fun String.hexAt(index: Int): Int? {
    val high = getOrNull(index + 1)?.digitToIntOrNull(radix = HEX_RADIX)
    val low = getOrNull(index + 2)?.digitToIntOrNull(radix = HEX_RADIX)
    return if (this[index] == '%' && high != null && low != null) high * HEX_RADIX + low else null
}
