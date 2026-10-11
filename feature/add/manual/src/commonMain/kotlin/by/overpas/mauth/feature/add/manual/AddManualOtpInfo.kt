package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.base32DecodeNoPadding

internal fun AddManualStore.State.toOtpInfo(id: String): OtpInfo {
    val decodedSecret = Secret(secret.normalizeSecret().base32DecodeNoPadding())
    return OtpInfo(
        id = id,
        name = name,
        issuer = issuer.ifBlank { null },
        note = note,
        config = when (type) {
            OtpType.HOTP -> HotpConfig(
                hashingAlgorithm = hashingAlgorithm,
                digits = digits,
                secret = decodedSecret,
                counter = counter ?: 0,
            )

            OtpType.TOTP -> TotpConfig(
                hashingAlgorithm = hashingAlgorithm,
                digits = digits,
                secret = decodedSecret,
                period = period,
            )
        },
    )
}
