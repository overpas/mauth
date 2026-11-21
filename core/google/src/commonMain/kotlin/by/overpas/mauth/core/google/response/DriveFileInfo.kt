package by.overpas.mauth.core.google.response

import kotlinx.serialization.Serializable

@Serializable
internal data class DriveFileInfo(
    val id: String,
    val version: String = "",
)
