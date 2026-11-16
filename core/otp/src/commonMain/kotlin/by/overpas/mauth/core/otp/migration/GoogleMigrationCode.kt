package by.overpas.mauth.core.otp.migration

data class GoogleMigrationCode(
    val text: TransferCodeText,
    val accountCount: Int,
)
