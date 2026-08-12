package by.overpas.mauth.core.db

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.otp.TotpConfig
import dev.zacsweers.metro.Inject
import kotlin.time.Duration.Companion.seconds

@Inject
class OtpEntryMapper {

    fun map(otpEntry: OtpEntry): OtpInfo = with(otpEntry) {
        val otpConfig = when (otpType) {
            OtpType.TOTP.name -> TotpConfig(
                hashingAlgorithm = HashingAlgorithm.valueOf(hashingAlgorithm),
                digits = digits.toInt(),
                key = secret,
                period = period?.seconds ?: 30.seconds,
            )

            OtpType.HOTP.name -> HotpConfig(
                hashingAlgorithm = HashingAlgorithm.valueOf(hashingAlgorithm),
                digits = digits.toInt(),
                key = secret,
                counter = counter ?: 0L,
            )

            else -> error("Unknown otp type: $otpType")
        }
        OtpInfo(
            id = id,
            name = name,
            issuer = issuer,
            note = note,
            usageCount = usageCount,
            config = otpConfig,
        )
    }

    fun map(otpInfo: OtpInfo): OtpEntry = with(otpInfo) {
        val config = config
        OtpEntry(
            id = id,
            name = name,
            issuer = issuer,
            note = note,
            usageCount = usageCount,
            otpType = when (config) {
                is HotpConfig -> OtpType.HOTP.name
                is TotpConfig -> OtpType.TOTP.name
            },
            secret = config.key,
            digits = config.digits.toLong(),
            hashingAlgorithm = config.hashingAlgorithm.name,
            counter = if (config is HotpConfig) config.counter else null,
            period = if (config is TotpConfig) config.period.inWholeSeconds else null,
        )
    }
}
