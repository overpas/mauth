package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.db.sync.SyncSnapshot
import by.overpas.mauth.core.google.drive.DriveFile

internal data class DriveBackup(
    val file: DriveFile,
    val snapshot: SyncSnapshot,
)
