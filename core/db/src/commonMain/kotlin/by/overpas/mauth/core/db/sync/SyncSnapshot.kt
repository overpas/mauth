package by.overpas.mauth.core.db.sync

data class SyncSnapshot(
    val entries: List<SyncEntry>,
    val removals: List<SyncRemoval>,
)
