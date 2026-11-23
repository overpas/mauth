package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.OtpSyncDb
import by.overpas.mauth.core.google.DriveFile
import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.sync.backup.SyncDriveBackupRepository
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.error.SyncFailure
import by.overpas.mauth.core.sync.merge.MergeResult
import by.overpas.mauth.core.sync.status.SyncStatusStore
import dev.zacsweers.metro.Inject

@Inject
internal class SyncAttempt(
    private val otpSyncDb: OtpSyncDb,
    private val driveBackupRepository: SyncDriveBackupRepository,
    private val syncScenarioPlanner: SyncScenarioPlanner,
    private val syncStatusStore: SyncStatusStore,
) {

    suspend fun perform(isFinal: Boolean): Result<AttemptOutcome> =
        driveBackupRepository.find().flatMap { backup ->
            val scenario = syncScenarioPlanner.plan(
                local = otpSyncDb.snapshot(),
                backup = backup,
                hasSynced = syncStatusStore.read().lastSync != null,
            )
            when (scenario) {
                SyncScenario.BackupDeleted -> {
                    Result.failure(SyncFailure(SyncError.BackupDeleted))
                }

                is SyncScenario.FirstUpload -> {
                    upload(file = null, result = scenario.result, isFinal = isFinal)
                }

                is SyncScenario.DeviceUpdate -> {
                    val isApplied = otpSyncDb.apply(
                        base = scenario.result.base,
                        changes = scenario.result.changes,
                    )
                    val outcome = if (isApplied || isFinal) {
                        AttemptOutcome.Synced
                    } else {
                        AttemptOutcome.Conflict
                    }
                    Result.success(outcome)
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
        driveBackupRepository.save(file, result.merged).flatMap { uploaded ->
            driveBackupRepository.version(uploaded).map { current ->
                when {
                    current.version != uploaded.version && !isFinal -> AttemptOutcome.Conflict

                    otpSyncDb.apply(base = result.base, changes = result.changes) || isFinal ->
                        AttemptOutcome.Synced

                    else -> AttemptOutcome.Conflict
                }
            }
        }
}
