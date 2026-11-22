package by.overpas.mauth.core.google.oauth

private const val HEX_RADIX = 16
private const val ENCODED_LENGTH = 3

internal fun String.percentDecode(): String {
    val bytes = ArrayList<Byte>(length)
    var index = 0
    while (index < length) {
        val char = this[index]
        val hex = if (char == '%' && index + ENCODED_LENGTH <= length) {
            substring(index + 1, index + ENCODED_LENGTH).toIntOrNull(HEX_RADIX)
        } else {
            null
        }
        when {
            hex != null -> {
                bytes.add(hex.toByte())
                index += ENCODED_LENGTH
            }

            char == '+' -> {
                bytes.add(' '.code.toByte())
                index++
            }

            else -> {
                char.toString().encodeToByteArray().forEach(bytes::add)
                index++
            }
        }
    }
    return bytes.toByteArray().decodeToString()
}
