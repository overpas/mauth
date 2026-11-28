package by.overpas.mauth.core.db

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpConfigParts
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.toOtpConfig
import dev.zacsweers.metro.Inject
import kotlin.time.Duration.Companion.seconds

@Inject
class OtpEntryMapper {

    fun map(otpEntry: OtpEntry): OtpInfo? =
        with(otpEntry) {
            val type = OtpType.entries.find { it.name == otpType }
            val algorithm = HashingAlgorithm.entries.find { it.name == hashingAlgorithm }
            if (type == null || algorithm == null) {
                null
            } else {
                val parts = OtpConfigParts(
                    type = type,
                    hashingAlgorithm = algorithm,
                    digits = digits.toInt(),
                    secret = Secret(secret),
                    period = period?.seconds,
                    counter = counter,
                )
                parts.toOtpConfig().getOrNull()?.let { config ->
                    OtpInfo(
                        id = id,
                        name = name,
                        issuer = issuer,
                        note = note,
                        usageCount = usageCount,
                        config = config,
                    )
                }
            }
        }

    fun map(otpInfo: OtpInfo): OtpEntry =
        with(otpInfo) {
            val config = config
            OtpEntry(
                id = id,
                name = name,
                issuer = issuer,
                note = note,
                usageCount = usageCount,
                updatedAt = 0L,
                otpType = when (config) {
                    is HotpConfig -> OtpType.HOTP.name
                    is TotpConfig -> OtpType.TOTP.name
                },
                secret = config.secret.bytes(),
                digits = config.digits.toLong(),
                hashingAlgorithm = config.hashingAlgorithm.name,
                counter = if (config is HotpConfig) config.counter else null,
                period = if (config is TotpConfig) config.period.inWholeSeconds else null,
            )
        }
}
