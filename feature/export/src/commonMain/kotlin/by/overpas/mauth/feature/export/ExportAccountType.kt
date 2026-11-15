package by.overpas.mauth.feature.export

import by.overpas.mauth.core.otp.OtpType

data class ExportAccountType(
    val kind: OtpType,
    val digits: Int,
    val periodSeconds: Long,
)
