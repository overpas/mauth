package by.overpas.mauth.eval.metrics

import by.overpas.mauth.eval.Case
import by.overpas.mauth.eval.Execution
import by.overpas.mauth.eval.changedLines

class LocMeasurement : Measurement {

    override operator fun invoke(
        case: Case,
        rep: Int,
        execution: Execution,
    ): Long? =
        changedLines(worktree = execution.worktree, base = execution.base)
}
