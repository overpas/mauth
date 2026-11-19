package by.overpas.mauth.core.db

data class SyncSnapshot(
    val entries: List<SyncEntry>,
    val removals: List<SyncRemoval>,
)
