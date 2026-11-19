package by.overpas.mauth.core.google.oauth

private const val HEX_DIGITS = "0123456789ABCDEF"
private const val NIBBLE_BITS = 4
private const val NIBBLE_MASK = 0x0F
private const val BYTE_MASK = 0xFF

internal fun String.percentEncode(): String =
    buildString {
        this@percentEncode.encodeToByteArray().forEach { byte ->
            val value = byte.toInt() and BYTE_MASK
            val char = value.toChar()
            if (char.isUnreserved()) {
                append(char)
            } else {
                append('%')
                append(HEX_DIGITS[value shr NIBBLE_BITS])
                append(HEX_DIGITS[value and NIBBLE_MASK])
            }
        }
    }

private fun Char.isUnreserved(): Boolean =
    this in 'A'..'Z' || this in 'a'..'z' || this in '0'..'9' || this in "-._~"
