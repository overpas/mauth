package by.overpas.mauth.core.db

data class SyncChanges(
    val upsert: List<SyncEntry>,
    val deleteIds: List<String>,
    val removals: List<SyncRemoval>,
    val renames: Map<String, String> = emptyMap(),
)
