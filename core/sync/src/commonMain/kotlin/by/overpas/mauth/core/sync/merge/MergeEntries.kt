package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.SyncEntry
import by.overpas.mauth.core.db.SyncRemoval
import by.overpas.mauth.core.db.SyncSnapshot

internal fun mergeEntries(
    local: Map<String, SyncEntry>,
    remote: Map<String, SyncEntry>,
    removedAt: Map<String, Long>,
): SyncSnapshot {
    val kept = (local.values + remote.values)
        .groupBy { it.info.id }
        .mapValues { (_, candidates) -> candidates.reduce(::resolveEntry) }
        .filter { (id, entry) -> entry.updatedAt >= removedAt.getOrElse(id) { entry.updatedAt } }
    return SyncSnapshot(
        entries = kept.values.toList(),
        removals = removedAt
            .filterKeys { id -> id !in kept }
            .map { (id, time) -> SyncRemoval(id = id, removedAt = time) },
    )
}
