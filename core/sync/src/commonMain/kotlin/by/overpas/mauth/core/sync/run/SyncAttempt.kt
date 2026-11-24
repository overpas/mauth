package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.sync.OtpSyncDb
import by.overpas.mauth.core.google.drive.DriveFile
import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.sync.backup.DriveBackupRepository
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.error.SyncException
import by.overpas.mauth.core.sync.merge.MergeResult
import by.overpas.mauth.core.sync.status.SyncStatusStore
import dev.zacsweers.metro.Inject

@Inject
internal class SyncAttempt(
    private val otpSyncDb: OtpSyncDb,
    private val driveBackupRepository: DriveBackupRepository,
    private val syncPlanner: SyncPlanner,
    private val syncStatusStore: SyncStatusStore,
) {

    suspend fun perform(): Result<AttemptOutcome> =
        driveBackupRepository.find().flatMap { backup ->
            val plan = syncPlanner.plan(
                local = otpSyncDb.snapshot(),
                backup = backup,
                hasSynced = syncStatusStore.read().lastSync != null,
            )
            when (plan) {
                SyncPlan.BackupDeleted -> {
                    Result.failure(SyncException(SyncError.BackupDeleted))
                }

                is SyncPlan.FirstUpload -> {
                    upload(file = null, result = plan.result)
                }

                is SyncPlan.DeviceUpdate -> {
                    val isApplied = otpSyncDb.apply(
                        base = plan.result.base,
                        changes = plan.result.changes,
                    )
                    Result.success(isApplied)
                }

                is SyncPlan.Upload -> {
                    upload(file = plan.file, result = plan.result)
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
                uploaded.revision != null &&
                    uploaded.revision == current.revision &&
                    otpSyncDb.apply(base = result.base, changes = result.changes)
            }
        }
}
