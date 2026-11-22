package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.OtpSyncDb
import by.overpas.mauth.core.google.DriveFile
import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.sync.backup.DefaultDriveBackupRepository
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.error.SyncFailure
import by.overpas.mauth.core.sync.merge.MergeResult
import by.overpas.mauth.core.sync.status.SyncStatusStore
import dev.zacsweers.metro.Inject

@Inject
internal class SyncAttempt(
    private val otpSync: OtpSyncDb,
    private val backups: DefaultDriveBackupRepository,
    private val planner: SyncScenarioPlanner,
    private val statusStore: SyncStatusStore,
) {

    suspend fun perform(isFinal: Boolean): Result<AttemptOutcome> =
        backups.find().flatMap { backup ->
            val scenario = planner.plan(
                local = otpSync.snapshot(),
                backup = backup,
                hasSynced = statusStore.read().lastSync != null,
            )
            when (scenario) {
                SyncScenario.BackupDeleted -> {
                    Result.failure(SyncFailure(SyncError.BackupDeleted))
                }

                is SyncScenario.FirstUpload -> {
                    upload(file = null, result = scenario.result, isFinal = isFinal)
                }

                is SyncScenario.DeviceUpdate -> {
                    otpSync.apply(scenario.result.changes)
                    Result.success(AttemptOutcome.Synced)
                }

                is SyncScenario.Upload -> {
                    upload(file = scenario.file, result = scenario.result, isFinal = isFinal)
                }
            }
        }

    private suspend fun upload(
        file: DriveFile?,
        result: MergeResult,
        isFinal: Boolean,
    ): Result<AttemptOutcome> =
        backups.save(file, result.merged).flatMap { uploaded ->
            backups.version(uploaded).map { current ->
                if (current.version != uploaded.version && !isFinal) {
                    AttemptOutcome.Conflict
                } else {
                    otpSync.apply(result.changes)
                    AttemptOutcome.Synced
                }
            }
        }
}
