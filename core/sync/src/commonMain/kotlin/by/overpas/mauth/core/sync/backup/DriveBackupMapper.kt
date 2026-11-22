package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.db.SyncEntry
import by.overpas.mauth.core.db.SyncRemoval
import by.overpas.mauth.core.db.SyncSnapshot
import by.overpas.mauth.core.google.DriveFile
import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.base32DecodeNoPadding
import by.overpas.mauth.core.otp.base32EncodeNoPadding
import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.serialization.decode
import by.overpas.mauth.core.serialization.encode
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.error.SyncFailure
import dev.zacsweers.metro.Inject
import kotlin.time.Duration.Companion.seconds

private const val FORMAT_VERSION = 1

@Inject
internal class DriveBackupMapper(private val jsonCodec: JsonCodec) {

    fun encode(snapshot: SyncSnapshot): String =
        jsonCodec.encode(
            DriveBackupContent(
                formatVersion = FORMAT_VERSION,
                accounts = snapshot.entries.map(::map),
                removed = snapshot.removals.map { DriveBackupRemoval(it.id, it.removedAt) },
            ),
        )

    fun decode(
        file: DriveFile,
        text: String,
    ): Result<DriveBackup> =
        jsonCodec.decode<DriveBackupHeader>(text).flatMap { header ->
            if (header.formatVersion > FORMAT_VERSION) {
                Result.failure(SyncFailure(SyncError.NewerVersion))
            } else {
                jsonCodec.decode<DriveBackupContent>(text).map { content ->
                    DriveBackup(
                        file = file,
                        snapshot = SyncSnapshot(
                            entries = content.accounts.mapNotNull(::map),
                            removals = content.removed.map { SyncRemoval(it.id, it.removedAt) },
                        ),
                    )
                }
            }
        }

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
