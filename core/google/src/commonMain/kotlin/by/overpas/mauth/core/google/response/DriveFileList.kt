package by.overpas.mauth.core.google.response

import kotlinx.serialization.Serializable

@Serializable
internal data class DriveFileList(val files: List<DriveFileInfo> = emptyList())
