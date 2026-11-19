package by.overpas.mauth.core.sync

import dev.zacsweers.metro.Inject
import kotlin.time.Instant

private const val MAX_ATTEMPTS = 3

@Inject
internal class SyncRun(
    private val attempt: SyncAttempt,
    private val failures: SyncFailureHandler,
    private val statusStore: SyncStatusStore,
    private val syncSwitch: SyncSwitch,
    private val currentTime: () -> Instant,
) {

    suspend fun run(): Result<Unit> {
        if (!syncSwitch.isOn) {
            return Result.success(Unit)
        }
        val result = attempts(MAX_ATTEMPTS)
        result.fold(
            onSuccess = { statusStore.recordSuccess(currentTime()) },
            onFailure = { failure -> failures.handle(failure) },
        )
        return result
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
