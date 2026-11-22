package by.overpas.mauth.core.sync.backup

import kotlinx.serialization.Serializable

@Serializable
internal data class DriveBackupHeader(val formatVersion: Int)
