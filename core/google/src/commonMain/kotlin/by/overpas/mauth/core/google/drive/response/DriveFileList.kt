package by.overpas.mauth.core.google.drive.response

import kotlinx.serialization.Serializable

@Serializable
internal data class DriveFileList(val files: List<DriveFileInfo> = emptyList())
