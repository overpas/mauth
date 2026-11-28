package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.sync.SyncSnapshot
import by.overpas.mauth.core.sync.backup.DriveBackup
import by.overpas.mauth.core.sync.merge.SnapshotMerger
import dev.zacsweers.metro.Inject

private val EMPTY_SNAPSHOT = SyncSnapshot(entries = emptyList(), removals = emptyList())

@Inject
internal class SyncPlanner(private val snapshotMerger: SnapshotMerger) {

    fun plan(
        local: SyncSnapshot,
        backup: DriveBackup?,
        hasSynced: Boolean,
    ): SyncPlan =
        when (backup) {
            null if hasSynced -> {
                SyncPlan.BackupDeleted
            }

            null -> {
                SyncPlan.FirstUpload(
                    snapshotMerger.firstMerge(local = local, remote = EMPTY_SNAPSHOT),
                )
            }

            else -> {
                val result = if (hasSynced) {
                    snapshotMerger.merge(local = local, remote = backup.snapshot)
                } else {
                    snapshotMerger.firstMerge(local = local, remote = backup.snapshot)
                }
                if (result.isUploadNeeded) {
                    SyncPlan.Upload(file = backup.file, result = result)
                } else {
                    SyncPlan.DeviceUpdate(result)
                }
            }
        }
}
