package by.overpas.mauth.core.google.drive.response

import kotlinx.serialization.Serializable

@Serializable
internal data class DriveFileInfo(
    val id: String,
    val headRevisionId: String? = null,
)
