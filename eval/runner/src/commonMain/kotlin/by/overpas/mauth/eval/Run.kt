package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.Metric
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlin.uuid.Uuid

private const val WORKTREE_ID_LENGTH = 8

internal class Run(
    val project: String,
    val logDir: String,
    val reps: Int,
    val baseline: Map<String, BaselineEntry>,
    val metrics: List<Metric>,
    val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {

    private val worktreePrefix = "eval-${Uuid.random().toHexString().take(WORKTREE_ID_LENGTH)}"

    val settings = agentSettings(project)

    val base = headCommit(project)

    val branchesBefore = branches(project)

    fun caseLogDir(case: Case): String =
        "$logDir/${case.id}"

    fun worktreeName(repetition: Repetition): String =
        "$worktreePrefix-${repetition.case.id}_${repetition.number}"

    fun worktreePath(repetition: Repetition): String =
        claudeWorktreePath(project, worktreeName(repetition))
}
