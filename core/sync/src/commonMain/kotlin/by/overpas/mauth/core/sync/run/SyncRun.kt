package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.error.SyncFailure
import by.overpas.mauth.core.sync.status.SyncStatusStore
import by.overpas.mauth.core.work.BackgroundWork
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Instant

private const val MAX_ATTEMPTS = 3

internal const val SYNC_WORK_ID = "by.overpas.mauth.sync"

@Inject
@SingleIn(AppScope::class)
internal class SyncRun(
    private val syncAttempt: SyncAttempt,
    private val syncFailureHandler: SyncFailureHandler,
    private val syncStatusStore: SyncStatusStore,
    private val syncSwitch: SyncSwitch,
    private val currentTime: () -> Instant,
) : BackgroundWork {

    private val mutex = Mutex()

    override val id: String = SYNC_WORK_ID

    override suspend fun isEnabled(): Boolean =
        syncSwitch.isOn()

    override suspend fun run(): Result<Unit> =
        mutex.withLock {
            if (syncSwitch.isOn()) {
                attempts(MAX_ATTEMPTS).also { result ->
                    result.fold(
                        onSuccess = { syncStatusStore.recordSuccess(currentTime()) },
                        onFailure = { failure -> syncFailureHandler.handle(failure) },
                    )
                }
            } else {
                Result.success(Unit)
            }
        }

    private suspend fun attempts(attemptsLeft: Int): Result<Unit> =
        syncAttempt.perform().flatMap { outcome ->
            when (outcome) {
                AttemptOutcome.Synced -> Result.success(Unit)
                AttemptOutcome.Conflict if attemptsLeft > 1 -> attempts(attemptsLeft - 1)
                AttemptOutcome.Conflict -> Result.failure(SyncFailure(SyncError.Conflict))
            }
        }
}
