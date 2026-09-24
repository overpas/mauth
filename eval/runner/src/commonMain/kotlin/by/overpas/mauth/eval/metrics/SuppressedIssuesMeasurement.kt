package by.overpas.mauth.eval.metrics

import by.overpas.mauth.eval.Case
import by.overpas.mauth.eval.Execution
import by.overpas.mauth.eval.suppressedIssues

class SuppressedIssuesMeasurement : Measurement {

    override operator fun invoke(
        case: Case,
        rep: Int,
        execution: Execution,
    ): Long? =
        suppressedIssues(worktree = execution.worktree, base = execution.base)
}
