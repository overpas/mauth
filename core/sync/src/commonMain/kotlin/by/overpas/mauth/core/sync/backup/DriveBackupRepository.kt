package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.db.sync.SyncSnapshot
import by.overpas.mauth.core.google.drive.DriveFile

internal interface DriveBackupRepository {

    suspend fun find(): Result<DriveBackup?>

    suspend fun save(
        file: DriveFile?,
        snapshot: SyncSnapshot,
    ): Result<SaveOutcome>

    suspend fun delete(): Result<Unit>
}
