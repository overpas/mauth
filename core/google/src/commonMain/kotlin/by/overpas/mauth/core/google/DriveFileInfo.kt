package by.overpas.mauth.core.google

import kotlinx.serialization.Serializable

@Serializable
internal data class DriveFileInfo(
    val id: String,
    val version: String = "",
)
