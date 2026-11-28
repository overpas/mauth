package by.overpas.mauth.core.otp.migration

import by.overpas.mauth.core.otp.OtpConfig
import by.overpas.mauth.core.otp.OtpConfigParts
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.toOtpConfig

private const val TYPE_HOTP = 1
private const val TYPE_TOTP = 2

internal class MigrationAccountMapper {

    fun map(parameters: MigrationOtpParameters): GoogleMigrationAccount {
        val label = parameters.name.trim()
        val accountName = label.substringAfter(':').trim().ifEmpty { null }
        val accountIssuer = parameters.issuer.trim().ifEmpty { null }
            ?: label.substringBefore(':', missingDelimiterValue = "").trim().ifEmpty { null }
        val type = when (parameters.type) {
            TYPE_HOTP -> OtpType.HOTP
            TYPE_TOTP -> OtpType.TOTP
            else -> null
        }
        val config = type?.let { toOtpConfig(it, parameters) }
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

    private fun toOtpConfig(
        type: OtpType,
        parameters: MigrationOtpParameters,
    ): OtpConfig? {
        val hashingAlgorithm = parameters.hashingAlgorithm()
        val digitCount = parameters.digitCount()
        return if (
            parameters.secret.isNotEmpty() && hashingAlgorithm != null && digitCount != null
        ) {
            OtpConfigParts(
                type = type,
                hashingAlgorithm = hashingAlgorithm,
                digits = digitCount,
                secret = Secret(parameters.secret),
                period = null,
                counter = parameters.counter.takeIf { type == OtpType.HOTP },
            ).toOtpConfig().getOrNull()
        } else {
            null
        }
    }
}
