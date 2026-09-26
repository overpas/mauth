package by.overpas.mauth.eval

private const val CLAUDE_WORKTREES_DIR = ".claude/worktrees"
private const val CLAUDE_WORKTREE_BRANCH_PREFIX = "worktree-"

internal fun claudeWorktreePath(
    project: String,
    name: String,
): String =
    "$project/$CLAUDE_WORKTREES_DIR/$name"

internal fun removeClaudeWorktree(
    project: String,
    path: String,
    branchesBefore: Set<String>,
) {
    val checkedOut = "git -C ${path.quoted()} branch --show-current".exec()
        .takeIf { it.status == 0 }
        ?.output
    "git -C ${project.quoted()} worktree unlock ${path.quoted()}".exec()
    removeWorktree(project, path)
    setOfNotNull(claudeWorktreeBranch(path), checkedOut)
        .filter { branch -> branch.isNotBlank() && branch !in branchesBefore }
        .forEach { branch -> deleteBranch(project, branch) }
}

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
