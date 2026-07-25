package by.overpass.mauth.core.otp

data class HotpConfig(
    override val hashingAlgorithm: HashingAlgorithm,
    override val digits: Int,
    override val key: ByteArray,
    val counter: Long,
): OtpConfig {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as HotpConfig

        if (digits != other.digits) return false
        if (counter != other.counter) return false
        if (hashingAlgorithm != other.hashingAlgorithm) return false
        if (!key.contentEquals(other.key)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = digits
        result = 31 * result + counter.hashCode()
        result = 31 * result + hashingAlgorithm.hashCode()
        result = 31 * result + key.contentHashCode()
        return result
    }
}
