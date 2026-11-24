package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.OtpSyncDb
import by.overpas.mauth.core.google.drive.DriveFile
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

    suspend fun perform(): Result<AttemptOutcome> =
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
                    upload(file = null, result = scenario.result)
                }

                is SyncScenario.DeviceUpdate -> {
                    val isApplied = otpSyncDb.apply(
                        base = scenario.result.base,
                        changes = scenario.result.changes,
                    )
                    Result.success(isApplied)
                }

                is SyncScenario.Upload -> {
                    upload(file = scenario.file, result = scenario.result)
                }
            }
        }.map { isApplied ->
            if (isApplied) AttemptOutcome.Synced else AttemptOutcome.Conflict
        }

    private suspend fun upload(
        file: DriveFile?,
        result: MergeResult,
    ): Result<Boolean> =
        driveBackupRepository.save(file, result.merged).flatMap { uploaded ->
            driveBackupRepository.refresh(uploaded).map { current ->
                current.version == uploaded.version &&
                    otpSyncDb.apply(base = result.base, changes = result.changes)
            }
        }
}
