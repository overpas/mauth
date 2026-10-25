package by.overpas.mauth.core.otp.migration

sealed interface GoogleMigrationResult {

    data class Batch(
        val id: Int,
        val index: Int,
        val size: Int,
        val accounts: List<GoogleMigrationAccount>,
    ) : GoogleMigrationResult

    data object NotATransferCode : GoogleMigrationResult
}
