package by.overpas.mauth.core.otp.migration

import by.overpas.mauth.core.otp.OtpConfig

sealed interface GoogleMigrationAccount {

    val name: String?

    val issuer: String?

    data class Supported(
        override val name: String?,
        override val issuer: String?,
        val config: OtpConfig,
    ) : GoogleMigrationAccount

    data class Unsupported(
        override val name: String?,
        override val issuer: String?,
    ) : GoogleMigrationAccount
}
