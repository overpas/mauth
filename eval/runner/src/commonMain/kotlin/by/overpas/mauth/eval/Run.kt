package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.Metric
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

internal class Run(
    val project: String,
    val logDir: String,
    val reps: Int,
    val baseline: Map<String, BaselineEntry>,
    val metrics: List<Metric>,
    val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {

    val settings = denySettings(project)

    val base = headCommit(project)

    fun caseLogDir(case: Case): String =
        "$logDir/${case.id}"

    fun progress(
        case: Case,
        index: Int,
        total: Int,
    ): CaseProgress =
        CaseProgress(case = case, index = index, total = total)
}
