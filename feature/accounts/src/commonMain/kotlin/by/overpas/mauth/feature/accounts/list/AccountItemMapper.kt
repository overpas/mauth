package by.overpas.mauth.feature.accounts.list

import by.overpas.mauth.core.otp.GeneratedOtp
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.TotpConfig
import dev.zacsweers.metro.Inject

@Inject
internal class AccountItemMapper {

    fun map(
        otpInfo: OtpInfo,
        generated: GeneratedOtp,
    ): AccountItem =
        AccountItem(
            id = otpInfo.id,
            issuer = otpInfo.issuer,
            name = otpInfo.name,
            code = generated.code,
            kind = when (val config = otpInfo.config) {
                is HotpConfig -> AccountItem.Kind.Hotp(counter = config.counter)

                is TotpConfig -> AccountItem.Kind.Totp(
                    secondsLeft = generated.secondsLeft ?: config.period.inWholeSeconds.toInt(),
                    periodSeconds = config.period.inWholeSeconds.toInt(),
                )
            },
        )
}
