package by.overpas.mauth.core.sync

import by.overpas.mauth.core.db.SyncEntry

internal data class IdAdoption(
    val entries: List<SyncEntry>,
    val adoptedIds: Set<String>,
    val renames: Map<String, String>,
)
