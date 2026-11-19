package by.overpas.mauth.core.sync

import kotlinx.serialization.Serializable

@Serializable
internal data class CopyRemoval(
    val id: String,
    val removedAt: Long,
)
