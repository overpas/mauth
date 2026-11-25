package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.sync.SyncEntry
import by.overpas.mauth.core.db.sync.SyncRemoval

internal fun keepRemoved(
    entries: List<SyncEntry>,
    removals: List<SyncRemoval>,
): List<SyncEntry> {
    val removedAt = removals.associate { it.id to it.removedAt }
    return entries.map { entry ->
        val time = removedAt[entry.info.id] ?: entry.updatedAt
        entry.copy(updatedAt = maxOf(entry.updatedAt, time))
    }
}
