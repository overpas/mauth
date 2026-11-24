package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.db.SyncSnapshot
import by.overpas.mauth.core.google.drive.DriveFile

internal interface SyncDriveBackupRepository : DriveBackupRepository {

    suspend fun find(): Result<DriveBackup?>

    suspend fun save(
        file: DriveFile?,
        snapshot: SyncSnapshot,
    ): Result<DriveFile>

    suspend fun refresh(file: DriveFile): Result<DriveFile>
}
