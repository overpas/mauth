package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.Metric

internal class Run(
    val project: String,
    val logDir: String,
    val reps: Int,
    val baseline: Map<String, BaselineEntry>,
    val metrics: List<Metric>,
    val areBranchesKept: Boolean,
) {

    val worktrees = RunWorktrees(project)

    val settings = agentSettings(project)

    val base = headCommit(project)

    val branchesBefore = branches(project)

    fun caseLogDir(case: Case): String =
        "$logDir/${case.id}"
}
