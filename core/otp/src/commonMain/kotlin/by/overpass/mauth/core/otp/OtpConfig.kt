package by.overpass.mauth.core.otp

sealed interface OtpConfig {

    val hashingAlgorithm: HashingAlgorithm

    val digits: Int

    val key: ByteArray
}
