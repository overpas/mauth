package by.overpas.mauth.feature.add.importing.session

import by.overpas.mauth.core.otp.GoogleMigrationAccount

internal data class ReviewAccount(
    val key: Int,
    val account: GoogleMigrationAccount.Supported,
)
