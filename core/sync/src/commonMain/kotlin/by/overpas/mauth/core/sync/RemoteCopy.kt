package by.overpas.mauth.core.sync

import by.overpas.mauth.core.db.SyncSnapshot
import by.overpas.mauth.core.google.DriveFile

internal data class RemoteCopy(
    val file: DriveFile,
    val snapshot: SyncSnapshot,
)
