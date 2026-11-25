package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.sync.activation.SyncLock
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.error.SyncException
import by.overpas.mauth.core.sync.status.SyncStatusStore
import by.overpas.mauth.core.sync.work.SYNC_WORK_ID
import by.overpas.mauth.core.work.BackgroundWork
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Instant

private const val MAX_ATTEMPTS = 3

@Inject
@SingleIn(AppScope::class)
internal class SyncWork(
    private val syncAttempt: SyncAttempt,
    private val syncFailureRecorder: SyncFailureRecorder,
    private val syncStatusStore: SyncStatusStore,
    private val syncSwitch: SyncSwitch,
    private val syncLock: SyncLock,
    private val currentTime: () -> Instant,
) : BackgroundWork {

    override val id: String = SYNC_WORK_ID

    override suspend fun isEnabled(): Boolean =
        syncSwitch.isOn()

    override suspend fun run(): Result<Unit> =
        syncLock.withLock {
            if (syncSwitch.isOn()) {
                runUntilSynced(MAX_ATTEMPTS).also { result ->
                    result.fold(
                        onSuccess = { syncStatusStore.recordSuccess(currentTime()) },
                        onFailure = { failure -> syncFailureRecorder.record(failure) },
                    )
                }
            } else {
                Result.success(Unit)
            }
        }

    private suspend fun runUntilSynced(attemptsLeft: Int): Result<Unit> =
        syncAttempt.perform().flatMap { outcome ->
            when (outcome) {
                AttemptOutcome.Synced -> Result.success(Unit)
                AttemptOutcome.Conflict if attemptsLeft > 1 -> runUntilSynced(attemptsLeft - 1)
                AttemptOutcome.Conflict -> Result.failure(SyncException(SyncError.Conflict))
            }
        }
}
