package by.overpas.mauth.core.sync.backup

import kotlinx.serialization.Serializable

@Serializable
internal data class DriveBackupContent(
    val formatVersion: Int,
    val accounts: List<DriveBackupAccount>,
    val removed: List<DriveBackupRemoval>,
)
