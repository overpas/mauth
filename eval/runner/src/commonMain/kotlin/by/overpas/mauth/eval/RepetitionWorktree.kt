package by.overpas.mauth.eval

import kotlin.uuid.Uuid

private const val WORKTREE_ID_LENGTH = 8

internal fun worktreePrefix(): String =
    "eval-${Uuid.random().toHexString().take(WORKTREE_ID_LENGTH)}"

context(run: Run)
internal val Repetition.worktreeName: String
    get() = "${run.worktreePrefix}-${case.id}_$number"

context(run: Run)
internal val Repetition.worktreePath: String
    get() = claudeWorktreePath(run.project, worktreeName)
