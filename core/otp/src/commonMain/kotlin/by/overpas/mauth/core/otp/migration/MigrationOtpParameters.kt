package by.overpas.mauth.core.otp.migration

import by.overpas.mauth.core.otp.HashingAlgorithm
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

private const val ALGORITHM_SHA256 = 2
private const val ALGORITHM_SHA512 = 3
private const val DIGITS_EIGHT = 2
private const val DEFAULT_DIGITS = 6
private const val EIGHT_DIGITS = 8
private val DEFAULT_ALGORITHM_CODES = 0..1
private val DEFAULT_DIGITS_CODES = 0..1

@Serializable
internal class MigrationOtpParameters {

    @ProtoNumber(1)
    var secret: ByteArray = byteArrayOf()

    @ProtoNumber(2)
    var name: String = ""

    @ProtoNumber(3)
    var issuer: String = ""

    @ProtoNumber(4)
    var algorithm: Int = 0

    @ProtoNumber(5)
    var digits: Int = 0

    @ProtoNumber(6)
    var type: Int = 0

    @ProtoNumber(7)
    var counter: Long = 0L

    fun hashingAlgorithm(): HashingAlgorithm? =
        when (algorithm) {
            in DEFAULT_ALGORITHM_CODES -> HashingAlgorithm.SHA1
            ALGORITHM_SHA256 -> HashingAlgorithm.SHA256
            ALGORITHM_SHA512 -> HashingAlgorithm.SHA512
            else -> null
        }

    fun digitCount(): Int? =
        when (digits) {
            in DEFAULT_DIGITS_CODES -> DEFAULT_DIGITS
            DIGITS_EIGHT -> EIGHT_DIGITS
            else -> null
        }
}
