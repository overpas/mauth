package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.Metric

internal class Run(
    val project: String,
    val logDir: String,
    val reps: Int,
    val baseline: Map<String, BaselineEntry>,
    val metrics: List<Metric>,
    private val caseCount: Int,
) {

    val settings = denySettings(project)

    val base = headCommit(project)

    fun caseLogDir(case: Case): String =
        "$logDir/${case.id}"

    fun progress(
        case: Case,
        index: Int,
    ): CaseProgress =
        CaseProgress(case = case, index = index, total = caseCount)
}
