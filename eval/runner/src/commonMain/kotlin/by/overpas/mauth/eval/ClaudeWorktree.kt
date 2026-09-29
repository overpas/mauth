package by.overpas.mauth.eval

import okio.Path
import okio.Path.Companion.toPath

private const val CLAUDE_WORKTREES_DIR = ".claude/worktrees"
private const val CLAUDE_WORKTREE_BRANCH_PREFIX = "worktree-"
private const val WORKTREE_LINE_PREFIX = "worktree "

private val EVAL_WORKTREE_NAME = Regex("eval-[0-9a-f]{8}-.+")

internal fun claudeWorktreePath(
    project: String,
    name: String,
): String =
    "${claudeWorktreesDir(project)}/$name"

private fun claudeWorktreesDir(project: String): String =
    "${mainWorktree(project)}/$CLAUDE_WORKTREES_DIR"

private fun mainWorktree(project: String): String =
    "git -C ${project.quoted()} rev-parse --path-format=absolute --git-common-dir".execOrThrow().parentDir()

internal fun removeClaudeWorktree(
    project: String,
    path: String,
): Set<String> {
    val checkedOut = "git -C ${path.quoted()} branch --show-current".exec()
        .takeIf { it.status == 0 }
        ?.output
    "git -C ${project.quoted()} worktree unlock ${path.quoted()}".exec()
    removeWorktree(project, path)
    return setOfNotNull(claudeWorktreeBranch(path), checkedOut)
        .filter { branch -> branch.isNotBlank() }
        .toSet()
}

internal fun deleteNewBranches(
    project: String,
    branches: Set<String>,
    branchesBefore: Set<String>,
) {
    (branches - branchesBefore).forEach { branch -> deleteBranch(project, branch) }
}

internal fun removeEmptyClaudeWorktreeDirs(project: String) {
    val dir = claudeWorktreesDir(project).toPath()
    val registered = registeredWorktrees(project)
    systemFileSystem.listOrNull(dir)
        .orEmpty()
        .filter { path -> EVAL_WORKTREE_NAME.matches(path.name) && path.toString() !in registered && path.isEmpty() }
        .forEach { path -> "rm -rf ${path.toString().quoted()}".exec() }
}

private fun Path.isEmpty(): Boolean =
    "find ${toString().quoted()} -type f -print -quit".exec().output.isEmpty()

private fun registeredWorktrees(project: String): Set<String> =
    "git -C ${project.quoted()} worktree list --porcelain".exec().output
        .lines()
        .filter { it.startsWith(WORKTREE_LINE_PREFIX) }
        .map { it.removePrefix(WORKTREE_LINE_PREFIX) }
        .toSet()

private fun claudeWorktreeBranch(path: String): String =
    "$CLAUDE_WORKTREE_BRANCH_PREFIX${path.substringAfterLast("/")}"

private fun deleteBranch(
    project: String,
    branch: String,
) {
    val deletion = "git -C ${project.quoted()} branch -D $branch".exec()
    if (deletion.status != 0) {
        printLine("$RUN_LABEL: the branch $branch is not deleted: ${deletion.output}")
    }
}
