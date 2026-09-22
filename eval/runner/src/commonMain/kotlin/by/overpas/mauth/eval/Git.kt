package by.overpas.mauth.eval

private const val WORKTREE_PREFIX = "mauth-"

internal data class Worktree(
    val path: String,
    val branch: String?,
)

internal fun worktrees(project: String): List<Worktree> {
    val result = "git -C ${project.quoted()} worktree list --porcelain".exec()
    if (result.status != 0) return emptyList()
    return result.output.split("\n\n").mapNotNull(::worktree)
}

private fun worktree(record: String): Worktree? {
    val lines = record.lines()
    val path = lines.firstOrNull { it.startsWith("worktree ") }
        ?.removePrefix("worktree ")
        ?: return null
    val branch = lines.firstOrNull { it.startsWith("branch ") }
        ?.removePrefix("branch ")
        ?.removePrefix("refs/heads/")
    return Worktree(path = path, branch = branch)
}

internal fun changedLines(
    project: String,
    branch: String,
): Long {
    val result = "git -C ${project.quoted()} diff --numstat HEAD...$branch".exec()
    if (result.status != 0) return 0L
    return result.output.lines()
        .filter { it.isNotBlank() }
        .sumOf { line -> line.lineCount() }
}

private fun String.lineCount(): Long {
    val columns = split("\t")
    return columns.getOrNull(0).toLineCount() + columns.getOrNull(1).toLineCount()
}

private fun String?.toLineCount(): Long = this?.toLongOrNull() ?: 0L

internal fun removeBranch(
    project: String,
    branch: String,
    case: Case,
    rep: Int,
) {
    val worktreePath = "${project.parentDir()}/$WORKTREE_PREFIX$branch"
    "git -C ${project.quoted()} worktree remove --force ${worktreePath.quoted()}".exec()
    val deletion = "git -C ${project.quoted()} branch -D $branch".exec()
    if (deletion.status == 0) {
        printLine("${case.id} rep $rep: deleted the branch $branch")
    }
}

internal fun removeNewWorktrees(
    project: String,
    worktreesBefore: List<Worktree>,
    case: Case,
    rep: Int,
) {
    val knownPaths = worktreesBefore.map(Worktree::path).toSet()
    val siblingPrefix = "${project.parentDir()}/$WORKTREE_PREFIX"
    worktrees(project)
        .filter { it.path !in knownPaths && it.path.startsWith(siblingPrefix) }
        .forEach { worktree -> removeWorktree(project, worktree, case, rep) }
    "git -C ${project.quoted()} worktree prune".exec()
}

private fun removeWorktree(
    project: String,
    worktree: Worktree,
    case: Case,
    rep: Int,
) {
    printLine("${case.id} rep $rep: removing ${worktree.path}")
    val removal = "git -C ${project.quoted()} worktree remove --force ${worktree.path.quoted()}".exec()
    if (removal.status != 0) {
        printLine("${case.id} rep $rep: ${worktree.path} is not removed: ${removal.output}")
    }
    val branch = worktree.branch ?: return
    val deletion = "git -C ${project.quoted()} branch -D $branch".exec()
    if (deletion.status != 0) {
        printLine("${case.id} rep $rep: the branch $branch is not deleted: ${deletion.output}")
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
    case: Case,
    rep: Int,
) {
    val left = branches(project) - branchesBefore
    if (left.isEmpty()) return
    printLine("${case.id} rep $rep: the run kept branches, delete them when they are not needed:")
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
    case: Case,
    rep: Int,
) {
    val drift = status(project) - statusBefore
    if (drift.isEmpty()) return
    printLine("${case.id} rep $rep: the repository changed outside a worktree, left as it is:")
    drift.forEach { entry -> printLine("  $entry") }
}
