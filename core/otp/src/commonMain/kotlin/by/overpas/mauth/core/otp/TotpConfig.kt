package by.overpas.mauth.core.otp

import kotlin.time.Duration

data class TotpConfig(
    override val hashingAlgorithm: HashingAlgorithm,
    override val digits: Int,
    override val secret: Secret,
    val period: Duration,
) : OtpConfig
