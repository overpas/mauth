package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.SyncEntry
import by.overpas.mauth.core.db.SyncRemoval
import by.overpas.mauth.core.db.SyncSnapshot

internal fun mergeEntries(
    local: Map<String, SyncEntry>,
    remote: Map<String, SyncEntry>,
    removedAt: Map<String, Long>,
): SyncSnapshot {
    val ids = buildSet {
        addAll(local.keys)
        addAll(remote.keys)
        addAll(removedAt.keys)
    }
    val resolutions = ids.associateWith { id ->
        resolveEntry(
            candidates = listOfNotNull(local[id], remote[id]),
            removedAt = removedAt[id],
        )
    }
    return SyncSnapshot(
        entries = resolutions.values.filterIsInstance<EntryResolution.Kept>().map { it.entry },
        removals = resolutions.mapNotNull { (id, resolution) ->
            (resolution as? EntryResolution.Removed)?.let { removed ->
                SyncRemoval(
                    id,
                    removed.removedAt,
                )
            }
        },
    )
}
