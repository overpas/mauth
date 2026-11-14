package by.overpas.mauth.feature.add.importing.session

import by.overpas.mauth.core.otp.migration.GoogleMigrationAccount

data class ReviewAccount(
    val key: Int,
    val account: GoogleMigrationAccount.Supported,
)
