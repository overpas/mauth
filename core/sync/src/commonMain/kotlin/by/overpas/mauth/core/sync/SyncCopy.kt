package by.overpas.mauth.core.sync

import kotlinx.serialization.Serializable

@Serializable
internal data class SyncCopy(
    val formatVersion: Int,
    val accounts: List<CopyAccount>,
    val removed: List<CopyRemoval>,
)
