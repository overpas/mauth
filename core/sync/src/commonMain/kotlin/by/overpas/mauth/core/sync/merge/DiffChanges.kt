package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.SyncChanges
import by.overpas.mauth.core.db.SyncSnapshot

internal fun diffChanges(
    local: SyncSnapshot,
    merged: SyncSnapshot,
    adoption: IdAdoption,
): SyncChanges {
    val localById = local.entries.associateBy { it.info.id }
    val keptIds = merged.entries.map { it.info.id }.toSet()
    val knownRemovals = local.removals.toSet()
    return SyncChanges(
        upsert = merged.entries.filter { entry ->
            entry.info.id in adoption.adoptedIds ||
                localById[entry.info.id]?.withoutUsage() != entry.withoutUsage()
        },
        deleteIds = adoption.renames.filterValues { it !in keptIds }.keys.toList() +
            localById.keys.filter { it !in keptIds },
        renames = adoption.renames.filterValues { it in keptIds },
        removals = merged.removals.filter { it !in knownRemovals },
    )
}
