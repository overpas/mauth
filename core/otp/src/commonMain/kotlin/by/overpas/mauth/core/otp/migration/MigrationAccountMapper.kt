package by.overpas.mauth.core.otp.migration

import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpConfig
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import kotlin.time.Duration.Companion.seconds

private const val TYPE_HOTP = 1
private const val TYPE_TOTP = 2
private const val PERIOD_SECONDS = 30L

internal class MigrationAccountMapper {

    fun map(parameters: MigrationOtpParameters): GoogleMigrationAccount {
        val label = parameters.name.trim()
        val accountName = label.substringAfter(':').trim().ifEmpty { null }
        val accountIssuer = parameters.issuer.trim().ifEmpty { null }
            ?: label.substringBefore(':', missingDelimiterValue = "").trim().ifEmpty { null }
        val config = toOtpConfig(parameters)
        return if (config != null && (accountName != null || accountIssuer != null)) {
            GoogleMigrationAccount.Supported(
                name = accountName,
                issuer = accountIssuer,
                config = config,
            )
        } else {
            GoogleMigrationAccount.Unsupported(name = accountName, issuer = accountIssuer)
        }
    }

    private fun toOtpConfig(parameters: MigrationOtpParameters): OtpConfig? {
        val hashingAlgorithm = parameters.hashingAlgorithm()
        val digitCount = parameters.digitCount()
        return if (
            parameters.secret.isNotEmpty() && hashingAlgorithm != null && digitCount != null
        ) {
            val secret = Secret(parameters.secret)
            when (parameters.type) {
                TYPE_TOTP -> TotpConfig(
                    hashingAlgorithm = hashingAlgorithm,
                    digits = digitCount,
                    secret = secret,
                    period = PERIOD_SECONDS.seconds,
                )

                TYPE_HOTP -> parameters.counter.takeIf { it >= 0L }?.let { counter ->
                    HotpConfig(
                        hashingAlgorithm = hashingAlgorithm,
                        digits = digitCount,
                        secret = secret,
                        counter = counter,
                    )
                }

                else -> null
            }
        } else {
            null
        }
    }
}
