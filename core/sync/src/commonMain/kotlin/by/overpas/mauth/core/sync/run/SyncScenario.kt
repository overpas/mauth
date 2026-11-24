package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.google.drive.DriveFile
import by.overpas.mauth.core.sync.merge.MergeResult

internal sealed interface SyncScenario {

    data object BackupDeleted : SyncScenario

    data class FirstUpload(val result: MergeResult) : SyncScenario

    data class DeviceUpdate(val result: MergeResult) : SyncScenario

    data class Upload(
        val file: DriveFile,
        val result: MergeResult,
    ) : SyncScenario
}
