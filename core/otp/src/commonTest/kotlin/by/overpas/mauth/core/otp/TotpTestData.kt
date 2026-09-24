package by.overpas.mauth.core.otp

import kotlin.time.Duration

internal data class TotpTestData(
    val hashingAlgorithm: HashingAlgorithm,
    val secret: Secret,
    val digits: Int,
    val period: Duration,
    val epochSeconds: Long,
    val expected: String,
)
