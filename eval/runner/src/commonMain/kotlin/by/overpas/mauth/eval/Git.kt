package by.overpas.mauth.eval

internal const val RUN_LABEL = "the run"

private const val WORKTREE_LINE_PREFIX = "worktree "

internal fun headCommit(project: String): String =
    "git -C ${project.quoted()} rev-parse HEAD".execOrThrow()

internal fun changedLines(
    worktree: String,
    base: String,
): Long {
    val result = "git -C ${worktree.quoted()} diff --numstat $base HEAD".exec()
    if (result.status != 0) return 0L
    return result.output.lines()
        .filter { it.isNotBlank() }
        .sumOf { line -> line.lineCount() }
}

private fun String.lineCount(): Long {
    val columns = split("\t")
    return columns.getOrNull(0).toLineCount() + columns.getOrNull(1).toLineCount()
}

private fun String?.toLineCount(): Long =
    this?.toLongOrNull() ?: 0L

internal fun pruneWorktrees(project: String) {
    "git -C ${project.quoted()} worktree prune".exec()
}

internal fun forkPoint(
    worktree: String,
    base: String,
): String {
    val result = "git -C ${worktree.quoted()} merge-base $base HEAD".exec()
    return if (result.status == 0) result.output else base
}

internal fun removeWorktree(
    project: String,
    path: String,
) {
    printLine("$RUN_LABEL: removing $path")
    val removal = "git -C ${project.quoted()} worktree remove --force ${path.quoted()}".exec()
    if (removal.status != 0) {
        printLine("$RUN_LABEL: $path is not removed: ${removal.output}")
    }
}

internal fun registeredWorktrees(project: String): Set<String> =
    "git -C ${project.quoted()} worktree list --porcelain".exec().output
        .lines()
        .filter { it.startsWith(WORKTREE_LINE_PREFIX) }
        .map { it.removePrefix(WORKTREE_LINE_PREFIX) }
        .toSet()

internal fun deleteBranch(
    project: String,
    branch: String,
) {
    val deletion = "git -C ${project.quoted()} branch -D $branch".exec()
    if (deletion.status != 0) {
        printLine("$RUN_LABEL: the branch $branch is not deleted: ${deletion.output}")
    }
}

internal fun branches(project: String): Set<String> {
    val result = "git -C ${project.quoted()} branch --format='%(refname:short)'".exec()
    if (result.status != 0) return emptySet()
    return result.output.lines().filter { it.isNotBlank() }.toSet()
}

internal fun reportNewBranches(
    project: String,
    branchesBefore: Set<String>,
) {
    val left = branches(project) - branchesBefore
    if (left.isEmpty()) return
    printLine("$RUN_LABEL kept branches, delete them when they are not needed:")
    left.forEach { branch -> printLine("  git -C ${project.quoted()} branch -D $branch") }
}

internal fun status(project: String): Set<String> {
    val result = "git -C ${project.quoted()} status --porcelain".exec()
    if (result.status != 0) return emptySet()
    return result.output.lines().filter { it.isNotBlank() }.toSet()
}

internal fun reportDrift(
    project: String,
    statusBefore: Set<String>,
) {
    val drift = status(project) - statusBefore
    if (drift.isEmpty()) return
    printLine("$RUN_LABEL changed the repository outside the eval worktrees, left as it is:")
    drift.forEach { entry -> printLine("  $entry") }
}
