package by.overpas.mauth.feature.export.session

import by.overpas.mauth.core.otp.QrCodeText

sealed interface ExportCode {

    val text: QrCodeText

    data class Transfer(
        override val text: QrCodeText,
        val accountCount: Int,
    ) : ExportCode

    data class Single(
        override val text: QrCodeText,
        val account: ExportAccount,
    ) : ExportCode
}
