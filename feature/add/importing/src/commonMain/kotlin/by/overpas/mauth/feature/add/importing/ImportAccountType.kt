package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.otp.OtpType

data class ImportAccountType(
    val kind: OtpType,
    val digits: Int,
    val periodSeconds: Long,
)
