package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.db.SyncEntry
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.base32DecodeNoPadding
import by.overpas.mauth.core.otp.base32EncodeNoPadding
import dev.zacsweers.metro.Inject
import kotlin.time.Duration.Companion.seconds

@Inject
internal class DriveBackupMapper {

    fun map(entry: SyncEntry): DriveBackupAccount {
        val info = entry.info
        val config = info.config
        return DriveBackupAccount(
            id = info.id,
            issuer = info.issuer,
            name = info.name,
            secret = config.secret.bytes().base32EncodeNoPadding(),
            type = if (config is HotpConfig) OtpType.HOTP.name else OtpType.TOTP.name,
            algorithm = config.hashingAlgorithm.name,
            digits = config.digits,
            period = if (config is TotpConfig) config.period.inWholeSeconds else null,
            counter = if (config is HotpConfig) config.counter else null,
            note = info.note,
            updatedAt = entry.updatedAt,
        )
    }

    fun map(account: DriveBackupAccount): SyncEntry? {
        val algorithm = HashingAlgorithm.entries.firstOrNull { it.name == account.algorithm }
        val secret = runCatching { Secret(account.secret.base32DecodeNoPadding()) }.getOrNull()
        val config: OtpConfig? = when {
            algorithm == null || secret == null -> null

            account.type == OtpType.TOTP.name -> TotpConfig(
                hashingAlgorithm = algorithm,
                digits = account.digits,
                secret = secret,
                period = (account.period ?: DEFAULT_PERIOD_SECONDS).seconds,
            )

            account.type == OtpType.HOTP.name -> HotpConfig(
                hashingAlgorithm = algorithm,
                digits = account.digits,
                secret = secret,
                counter = account.counter ?: 0L,
            )

            else -> null
        }
        return config?.let { otpConfig ->
            SyncEntry(
                info = OtpInfo(
                    id = account.id,
                    name = account.name,
                    issuer = account.issuer,
                    note = account.note,
                    config = otpConfig,
                ),
                updatedAt = account.updatedAt,
            )
        }
    }

    private companion object {

        const val DEFAULT_PERIOD_SECONDS = 30L
    }
}
