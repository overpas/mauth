package by.overpas.mauth.feature.export.session

import by.overpas.mauth.core.otp.OtpConfig

data class ExportAccount(
    val id: String,
    val issuer: String?,
    val name: String?,
    val config: OtpConfig,
    val isTransferExportable: Boolean,
)
