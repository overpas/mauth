package by.overpas.mauth.core.sync

import by.overpas.mauth.core.db.OtpSyncDb
import by.overpas.mauth.core.db.SyncSnapshot
import by.overpas.mauth.core.google.DriveFile
import by.overpas.mauth.core.kotlinx.result.flatMap
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.first

private val EMPTY_SNAPSHOT = SyncSnapshot(entries = emptyList(), removals = emptyList())

@Inject
internal class SyncAttempt(
    private val otpSync: OtpSyncDb,
    private val copies: CopyRepository,
    private val merge: SyncMerge,
    private val statusStore: SyncStatusStore,
) {

    suspend fun perform(isFinal: Boolean): Result<AttemptOutcome> =
        copies.find().flatMap { remote ->
            val hasSynced = statusStore.status.first().lastSync != null
            if (remote == null && hasSynced) {
                Result.failure(SyncFailure(SyncError.CopyDeleted))
            } else {
                val result = merge.merge(
                    local = otpSync.snapshot(),
                    remote = remote?.snapshot ?: EMPTY_SNAPSHOT,
                    adoptsIds = !hasSynced,
                )
                if (remote != null && !result.isUploadNeeded) {
                    otpSync.apply(result.changes)
                    Result.success(AttemptOutcome.Synced)
                } else {
                    copies.save(remote?.file, result.merged).flatMap { uploaded ->
                        settle(uploaded = uploaded, result = result, isFinal = isFinal)
                    }
                }
            }
        }

    private suspend fun settle(
        uploaded: DriveFile,
        result: MergeResult,
        isFinal: Boolean,
    ): Result<AttemptOutcome> =
        copies.version(uploaded).map { current ->
            if (current.version != uploaded.version && !isFinal) {
                AttemptOutcome.Conflict
            } else {
                otpSync.apply(result.changes)
                AttemptOutcome.Synced
            }
        }
}
