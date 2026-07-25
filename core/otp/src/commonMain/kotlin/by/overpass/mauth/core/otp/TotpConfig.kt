package by.overpass.mauth.core.otp

import kotlin.time.Duration

data class TotpConfig(
    override val hashingAlgorithm: HashingAlgorithm,
    override val digits: Int,
    override val key: ByteArray,
    val period: Duration,
): OtpConfig {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as TotpConfig

        if (digits != other.digits) return false
        if (hashingAlgorithm != other.hashingAlgorithm) return false
        if (!key.contentEquals(other.key)) return false
        if (period != other.period) return false

        return true
    }

    override fun hashCode(): Int {
        var result = digits
        result = 31 * result + hashingAlgorithm.hashCode()
        result = 31 * result + key.contentHashCode()
        result = 31 * result + period.hashCode()
        return result
    }
}
