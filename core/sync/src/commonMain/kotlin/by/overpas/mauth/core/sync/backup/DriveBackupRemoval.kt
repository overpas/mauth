package by.overpas.mauth.core.sync.backup

import kotlinx.serialization.Serializable

@Serializable
internal data class DriveBackupRemoval(
    val id: String,
    val removedAt: Long,
)
