package by.overpas.mauth.feature.export.session

import by.overpas.mauth.core.otp.migration.TransferCodeText

data class ExportCode(
    val text: TransferCodeText,
    val accountCount: Int,
    val account: ExportAccount? = null,
)
