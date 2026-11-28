package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.sync.SyncSnapshot
import dev.zacsweers.metro.Inject

@Inject
internal class SnapshotMerger {

    fun firstMerge(
        local: SyncSnapshot,
        remote: SyncSnapshot,
    ): MergeResult {
        val adoption = adoptRemoteIds(local = local.entries, remote = remote.entries)
        return merge(
            local = local,
            remote = remote,
            adoption = adoption.copy(
                entries = keepRemoved(entries = adoption.entries, removals = remote.removals),
            ),
        )
    }

    fun merge(
        local: SyncSnapshot,
        remote: SyncSnapshot,
    ): MergeResult =
        merge(
            local = local,
            remote = remote,
            adoption = adoptRemoteIds(local = local.entries, remote = remote.entries),
        )

    private fun merge(
        local: SyncSnapshot,
        remote: SyncSnapshot,
        adoption: IdAdoption,
    ): MergeResult {
        val merged = mergeEntries(
            local = adoption.entries.associateBy { it.info.id },
            remote = remote.entries.associateBy { it.info.id },
            removedAt = (local.removals + remote.removals)
                .groupBy({ it.id }, { it.removedAt })
                .mapValues { (_, times) -> times.max() },
        )
        return MergeResult(
            base = local,
            merged = merged,
            changes = diffChanges(
                adoptedLocal = local.copy(entries = adoption.entries),
                merged = merged,
                renames = adoption.renames,
            ),
            isUploadNeeded = merged.entries.map { it.withoutUsage() }.toSet() !=
                remote.entries.map { it.withoutUsage() }.toSet() ||
                merged.removals.toSet() != remote.removals.toSet(),
        )
    }
}
