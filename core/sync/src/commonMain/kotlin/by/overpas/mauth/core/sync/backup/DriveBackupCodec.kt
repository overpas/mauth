package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.db.sync.SyncEntry
import by.overpas.mauth.core.db.sync.SyncSnapshot
import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.serialization.decode
import by.overpas.mauth.core.serialization.encode
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.error.SyncException
import dev.zacsweers.metro.Inject

private const val FORMAT_VERSION = 1

@Inject
internal class DriveBackupCodec(
    private val jsonCodec: JsonCodec,
    private val driveBackupMapper: DriveBackupMapper,
) {

    fun encode(snapshot: SyncSnapshot): String =
        jsonCodec.encode(
            DriveBackupContent(
                formatVersion = FORMAT_VERSION,
                accounts = snapshot.entries.map(driveBackupMapper::mapToRemote),
                removed = snapshot.removals.map(driveBackupMapper::mapToRemote),
            ),
        )

    fun decode(text: String): Result<SyncSnapshot> =
        jsonCodec.decode<DriveBackupHeader>(text).orDamaged().flatMap { header ->
            if (header.formatVersion > FORMAT_VERSION) {
                Result.failure(SyncException(SyncError.NewerVersion))
            } else {
                jsonCodec.decode<DriveBackupContent>(text).orDamaged().flatMap { content ->
                    entries(content.accounts).map { entries ->
                        SyncSnapshot(
                            entries = entries,
                            removals = content.removed.map(driveBackupMapper::mapToLocal),
                        )
                    }
                }
            }
        }

    private fun entries(accounts: List<DriveBackupAccount>): Result<List<SyncEntry>> =
        accounts.fold(Result.success(emptyList())) { result, account ->
            result.flatMap { entries ->
                driveBackupMapper.mapToLocal(account).map { entries + it }
            }
        }

    private fun <T> Result<T>.orDamaged(): Result<T> =
        if (isFailure) Result.failure(SyncException(SyncError.BackupDamaged)) else this
}
