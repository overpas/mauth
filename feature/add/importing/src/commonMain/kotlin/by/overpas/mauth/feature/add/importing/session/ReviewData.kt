package by.overpas.mauth.feature.add.importing.session

import by.overpas.mauth.core.otp.migration.GoogleMigrationAccount

data class ReviewData(
    val fresh: List<ReviewAccount>,
    val skipped: List<ReviewAccount>,
    val unsupported: List<GoogleMigrationAccount.Unsupported>,
)
