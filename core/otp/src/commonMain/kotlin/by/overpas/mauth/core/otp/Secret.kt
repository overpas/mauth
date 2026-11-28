package by.overpas.mauth.core.otp

class Secret(value: ByteArray) {

    private val value = value.copyOf()

    fun bytes(): ByteArray =
        value.copyOf()

    override fun equals(other: Any?): Boolean =
        this === other || (other is Secret && value.contentEquals(other.value))

    override fun hashCode(): Int =
        value.contentHashCode()

    override fun toString(): String =
        "Secret(redacted)"
}
