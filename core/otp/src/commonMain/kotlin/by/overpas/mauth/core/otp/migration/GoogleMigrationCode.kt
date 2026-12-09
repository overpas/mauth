package by.overpas.mauth.core.otp.migration

import by.overpas.mauth.core.otp.QrCodeText

data class GoogleMigrationCode(
    val text: QrCodeText,
    val accountCount: Int,
)
