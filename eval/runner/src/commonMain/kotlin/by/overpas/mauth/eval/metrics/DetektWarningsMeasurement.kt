package by.overpas.mauth.eval.metrics

import by.overpas.mauth.eval.Case
import by.overpas.mauth.eval.Detekt
import by.overpas.mauth.eval.Execution

internal class DetektWarningsMeasurement(private val detekt: Detekt) : Measurement {

    override operator fun invoke(
        case: Case,
        rep: Int,
        execution: Execution,
    ): Long? =
        detekt.addedIssues(worktree = execution.worktree, base = execution.base)
}
