package by.overpas.mauth.eval

internal fun headCommit(project: String): String =
    "git -C ${project.quoted()} rev-parse HEAD".execOrThrow()

internal fun addWorktree(
    project: String,
    branch: String,
    base: String,
): String {
    val path = worktreePath(project, branch)
    "git -C ${project.quoted()} worktree add -b $branch ${path.quoted()} $base".execOrThrow()
    copyLocalProperties(project = project, worktree = path)
    return path
}

internal fun addDetachedWorktree(
    project: String,
    name: String,
    base: String,
): String {
    val path = worktreePath(project, name)
    "git -C ${project.quoted()} worktree add --detach ${path.quoted()} $base".execOrThrow()
    copyLocalProperties(project = project, worktree = path)
    return path
}

private fun copyLocalProperties(
    project: String,
    worktree: String,
) {
    val found = "cd ${project.quoted()} && find . -name local.properties -not -path '*/build/*'".exec()
    found.output.lines()
        .filter { it.isNotBlank() }
        .map { it.removePrefix("./") }
        .forEach { path ->
            "cp ${"$project/$path".quoted()} ${"$worktree/$path".quoted()}".exec()
        }
}
