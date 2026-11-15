package by.overpas.mauth.core.otp.migration

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig

private const val TYPE_HOTP = 1
private const val TYPE_TOTP = 2
private const val ALGORITHM_SHA1 = 1
private const val ALGORITHM_SHA256 = 2
private const val ALGORITHM_SHA512 = 3
private const val DIGITS_SIX = 1
private const val DIGITS_EIGHT = 2
private const val EIGHT_DIGITS = 8

internal class MigrationParametersMapper {

    fun map(account: GoogleMigrationAccount.Supported): MigrationOtpParameters {
        val config = account.config
        return MigrationOtpParameters().apply {
            secret = config.secret.bytes()
            name = label(account)
            issuer = account.issuer.orEmpty()
            algorithm = when (config.hashingAlgorithm) {
                HashingAlgorithm.SHA1 -> ALGORITHM_SHA1
                HashingAlgorithm.SHA256 -> ALGORITHM_SHA256
                HashingAlgorithm.SHA512 -> ALGORITHM_SHA512
            }
            digits = if (config.digits == EIGHT_DIGITS) DIGITS_EIGHT else DIGITS_SIX
            if (config is HotpConfig) {
                type = TYPE_HOTP
                counter = config.counter
            } else {
                type = TYPE_TOTP
            }
        }
    }

    private fun label(account: GoogleMigrationAccount.Supported): String {
        val name = account.name
        val issuer = account.issuer
        return if (name != null && issuer != null) "$issuer:$name" else name.orEmpty()
    }
}
