package by.overpas.mauth.core.google.drive.request

import kotlinx.serialization.Serializable

@Serializable
internal data class DriveFileMetadata(
    val name: String,
    val parents: List<String>,
)
