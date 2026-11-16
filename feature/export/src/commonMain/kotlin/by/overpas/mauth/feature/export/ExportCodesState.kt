package by.overpas.mauth.feature.export

import by.overpas.mauth.core.otp.migration.TransferCodeText

data class ExportCodesState(
    val text: TransferCodeText? = null,
    val number: Int = 0,
    val total: Int = 0,
    val accountCount: Int = 0,
    val marks: List<Boolean> = emptyList(),
    val isPreviousShown: Boolean = false,
    val isPreviousEnabled: Boolean = false,
    val isLastCode: Boolean = false,
)
