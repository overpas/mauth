package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.google.drive.DriveFile
import by.overpas.mauth.core.sync.merge.MergeResult

internal sealed interface SyncPlan {

    data object BackupDeleted : SyncPlan

    data class FirstUpload(val result: MergeResult) : SyncPlan

    data class DeviceUpdate(val result: MergeResult) : SyncPlan

    data class Upload(
        val file: DriveFile,
        val result: MergeResult,
    ) : SyncPlan
}
