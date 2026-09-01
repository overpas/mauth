package by.overpas.mauth.core.otp

data class HotpConfig(
    override val hashingAlgorithm: HashingAlgorithm,
    override val digits: Int,
    override val secret: Secret,
    val counter: Long,
) : OtpConfig
