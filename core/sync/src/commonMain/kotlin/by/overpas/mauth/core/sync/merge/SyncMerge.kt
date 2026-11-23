package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.SyncSnapshot
import dev.zacsweers.metro.Inject

@Inject
internal class SyncMerge {

    fun merge(
        local: SyncSnapshot,
        remote: SyncSnapshot,
        adoptsIds: Boolean,
    ): MergeResult {
        val adoption = if (adoptsIds) {
            adoptRemoteIds(local.entries, remote.entries)
        } else {
            IdAdoption(
                entries = local.entries,
                adoptedIds = emptySet(),
                renames = emptyMap(),
            )
        }
        val localById = adoption.entries.associateBy { it.info.id }
        val merged = mergeEntries(
            local = localById,
            remote = remote.entries.associateBy { it.info.id },
            removedAt = (local.removals + remote.removals)
                .groupBy({ it.id }, { it.removedAt })
                .mapValues { (_, times) -> times.max() },
        )
        return MergeResult(
            base = local,
            merged = merged,
            changes = diffChanges(
                local = SyncSnapshot(entries = adoption.entries, removals = local.removals),
                merged = merged,
                adoption = adoption,
            ),
            isUploadNeeded = merged.entries.map { it.withoutUsage() }.toSet() !=
                remote.entries.map { it.withoutUsage() }.toSet() ||
                merged.removals.toSet() != remote.removals.toSet(),
        )
    }
}
