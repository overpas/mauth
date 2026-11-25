package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.sync.SyncChanges
import by.overpas.mauth.core.db.sync.SyncSnapshot

internal fun diffChanges(
    adoptedLocal: SyncSnapshot,
    merged: SyncSnapshot,
    renames: Map<String, String>,
): SyncChanges {
    val localById = adoptedLocal.entries.associateBy { it.info.id }
    val adoptedIds = renames.values.toSet()
    val keptIds = merged.entries.map { it.info.id }.toSet()
    val knownRemovals = adoptedLocal.removals.toSet()
    return SyncChanges(
        upsert = merged.entries.filter { entry ->
            entry.info.id in adoptedIds ||
                localById[entry.info.id]?.withoutUsage() != entry.withoutUsage()
        },
        deleteIds = renames.filterValues { it !in keptIds }.keys.toList() +
            localById.keys.filter { it !in keptIds },
        renames = renames.filterValues { it in keptIds },
        removals = merged.removals.filter { it !in knownRemovals },
    )
}
