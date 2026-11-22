package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.status.SyncStatusStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Instant

private const val MAX_ATTEMPTS = 3

@Inject
@SingleIn(AppScope::class)
internal class SyncRun(
    private val attempt: SyncAttempt,
    private val failures: SyncFailureHandler,
    private val statusStore: SyncStatusStore,
    private val syncSwitch: SyncSwitch,
    private val currentTime: () -> Instant,
) : SyncRunner {

    private val mutex = Mutex()

    override suspend fun run(): Result<Unit> =
        mutex.withLock {
            if (syncSwitch.isOn()) {
                attempts(MAX_ATTEMPTS).also { result ->
                    result.fold(
                        onSuccess = { statusStore.recordSuccess(currentTime()) },
                        onFailure = { failure -> failures.handle(failure) },
                    )
                }
            } else {
                Result.success(Unit)
            }
        }

    private suspend fun attempts(attemptsLeft: Int): Result<Unit> =
        attempt.perform(isFinal = attemptsLeft <= 1).flatMap { outcome ->
            if (outcome == AttemptOutcome.Conflict) {
                attempts(attemptsLeft - 1)
            } else {
                Result.success(Unit)
            }
        }
}
