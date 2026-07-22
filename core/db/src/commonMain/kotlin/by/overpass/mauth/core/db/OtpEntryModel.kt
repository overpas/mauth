package by.overpass.mauth.core.db

data class OtpEntryModel(
    val id: String,
    val otpType: String,
    val name: String?,
    val issuer: String?,
    val note: String?,
    val secret: ByteArray,
    val digits: Long,
    val hashingAlgorithm: String,
    val counter: Long?,
    val period: Long?,
    val pin: String? = null,
    val usageCount: Long = 0L,
) {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as OtpEntryModel

        if (digits != other.digits) return false
        if (counter != other.counter) return false
        if (period != other.period) return false
        if (usageCount != other.usageCount) return false
        if (id != other.id) return false
        if (otpType != other.otpType) return false
        if (name != other.name) return false
        if (issuer != other.issuer) return false
        if (note != other.note) return false
        if (!secret.contentEquals(other.secret)) return false
        if (hashingAlgorithm != other.hashingAlgorithm) return false
        if (pin != other.pin) return false

        return true
    }

    override fun hashCode(): Int {
        var result = digits.hashCode()
        result = 31 * result + (counter?.hashCode() ?: 0)
        result = 31 * result + (period?.hashCode() ?: 0)
        result = 31 * result + usageCount.hashCode()
        result = 31 * result + id.hashCode()
        result = 31 * result + otpType.hashCode()
        result = 31 * result + (name?.hashCode() ?: 0)
        result = 31 * result + (issuer?.hashCode() ?: 0)
        result = 31 * result + (note?.hashCode() ?: 0)
        result = 31 * result + secret.contentHashCode()
        result = 31 * result + hashingAlgorithm.hashCode()
        result = 31 * result + (pin?.hashCode() ?: 0)
        return result
    }
}

internal fun OtpEntry.toModel(): OtpEntryModel =
    OtpEntryModel(
        id = id,
        otpType = otpType,
        name = name,
        issuer = issuer,
        note = note,
        secret = secret,
        digits = digits,
        hashingAlgorithm = hashingAlgorithm,
        counter = counter,
        period = period,
        pin = pin,
        usageCount = usageCount,
    )
