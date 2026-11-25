package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.sync.SyncEntry

internal data class IdAdoption(
    val entries: List<SyncEntry>,
    val renames: Map<String, String>,
)
