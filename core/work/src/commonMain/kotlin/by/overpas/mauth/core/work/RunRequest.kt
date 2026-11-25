package by.overpas.mauth.core.work

import kotlinx.coroutines.CompletableDeferred

internal data class RunRequest(
    val id: String,
    val result: CompletableDeferred<Result<Unit>>,
)
