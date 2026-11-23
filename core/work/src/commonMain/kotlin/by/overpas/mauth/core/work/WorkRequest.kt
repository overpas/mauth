package by.overpas.mauth.core.work

import kotlinx.coroutines.CompletableDeferred

internal data class WorkRequest(
    val id: String,
    val result: CompletableDeferred<Result<Unit>>,
)
