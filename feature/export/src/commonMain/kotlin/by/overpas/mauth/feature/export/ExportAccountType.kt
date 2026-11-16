package by.overpas.mauth.feature.export

sealed interface ExportAccountType {

    data class TotpPeriod(val seconds: Long) : ExportAccountType

    data class TotpDigits(val digits: Int) : ExportAccountType

    data object Hotp : ExportAccountType
}
