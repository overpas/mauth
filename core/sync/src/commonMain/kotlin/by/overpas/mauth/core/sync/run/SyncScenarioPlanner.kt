package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.SyncSnapshot
import by.overpas.mauth.core.sync.backup.DriveBackup
import by.overpas.mauth.core.sync.merge.SyncMerge
import dev.zacsweers.metro.Inject

private val EMPTY_SNAPSHOT = SyncSnapshot(entries = emptyList(), removals = emptyList())

@Inject
internal class SyncScenarioPlanner(private val syncMerge: SyncMerge) {

    fun plan(
        local: SyncSnapshot,
        backup: DriveBackup?,
        hasSynced: Boolean,
    ): SyncScenario =
        when (backup) {
            null if hasSynced -> {
                SyncScenario.BackupDeleted
            }

            null -> {
                SyncScenario.FirstUpload(
                    syncMerge.merge(local = local, remote = EMPTY_SNAPSHOT, adoptsIds = true),
                )
            }

            else -> {
                val result = syncMerge.merge(
                    local = local,
                    remote = backup.snapshot,
                    adoptsIds = !hasSynced,
                )
                if (result.isUploadNeeded) {
                    SyncScenario.Upload(file = backup.file, result = result)
                } else {
                    SyncScenario.DeviceUpdate(result)
                }
            }
        }
}
