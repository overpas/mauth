package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.db.sync.SyncEntry
import by.overpas.mauth.core.db.sync.SyncRemoval
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpConfigParts
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.base32EncodeNoPadding
import by.overpas.mauth.core.otp.toOtpConfig
import by.overpas.mauth.core.otp.toSecret
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.error.SyncException
import dev.zacsweers.metro.Inject
import kotlin.time.Duration.Companion.seconds

@Inject
internal class DriveBackupMapper {

    fun mapToRemote(entry: SyncEntry): DriveBackupAccount {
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

    fun mapToRemote(removal: SyncRemoval): DriveBackupRemoval =
        DriveBackupRemoval(id = removal.id, removedAt = removal.removedAt)

    fun mapToLocal(removal: DriveBackupRemoval): SyncRemoval =
        SyncRemoval(id = removal.id, removedAt = removal.removedAt)

    fun mapToLocal(account: DriveBackupAccount): Result<SyncEntry> {
        val type = OtpType.entries.firstOrNull { it.name == account.type }
        val algorithm = HashingAlgorithm.entries.firstOrNull { it.name == account.algorithm }
        val secret = account.secret.toSecret().getOrNull()?.takeIf { it.bytes().isNotEmpty() }
        return when {
            type == null || algorithm == null -> {
                Result.failure(SyncException(SyncError.NewerVersion))
            }

            secret == null -> {
                Result.failure(SyncException(SyncError.BackupDamaged))
            }

            else -> {
                OtpConfigParts(
                    type = type,
                    hashingAlgorithm = algorithm,
                    digits = account.digits,
                    secret = secret,
                    period = account.period?.seconds,
                    counter = account.counter,
                ).toOtpConfig().fold(
                    onSuccess = { config ->
                        val info = OtpInfo(
                            id = account.id,
                            name = account.name,
                            issuer = account.issuer,
                            note = account.note,
                            config = config,
                        )
                        Result.success(SyncEntry(info = info, updatedAt = account.updatedAt))
                    },
                    onFailure = { Result.failure(SyncException(SyncError.BackupDamaged)) },
                )
            }
        }
    }
}
