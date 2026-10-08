package by.overpas.mauth.eval

import kotlin.uuid.Uuid

private const val WORKTREE_ID_LENGTH = 8

internal class RunWorktrees(private val project: String) {

    private val prefix = "eval-${Uuid.random().toHexString().take(WORKTREE_ID_LENGTH)}"

    fun name(repetition: Repetition): String =
        "$prefix-${repetition.case.id}_${repetition.number}"

    fun path(repetition: Repetition): String =
        claudeWorktreePath(project, name(repetition))
}
