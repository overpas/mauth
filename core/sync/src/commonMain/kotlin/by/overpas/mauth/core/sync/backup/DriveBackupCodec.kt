package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.db.SyncEntry
import by.overpas.mauth.core.db.SyncRemoval
import by.overpas.mauth.core.db.SyncSnapshot
import by.overpas.mauth.core.google.drive.DriveFile
import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.serialization.decode
import by.overpas.mauth.core.serialization.encode
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.error.SyncFailure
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
                accounts = snapshot.entries.map(driveBackupMapper::map),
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
                jsonCodec.decode<DriveBackupContent>(text).flatMap { content ->
                    entries(content.accounts).map { entries ->
                        DriveBackup(
                            file = file,
                            snapshot = SyncSnapshot(
                                entries = entries,
                                removals = content.removed.map { SyncRemoval(it.id, it.removedAt) },
                            ),
                        )
                    }
                }
            }
        }

    private fun entries(accounts: List<DriveBackupAccount>): Result<List<SyncEntry>> =
        accounts.fold(Result.success(emptyList())) { result, account ->
            result.flatMap { entries -> driveBackupMapper.map(account).map { entries + it } }
        }
}
