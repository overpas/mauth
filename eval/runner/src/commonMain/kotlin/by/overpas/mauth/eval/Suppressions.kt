package by.overpas.mauth.eval

private val SUPPRESSION = Regex("""@(?:file:)?Suppress(?:Warnings)?\(([^)]*)\)""")
private val STRING_LITERAL = Regex(""""[^"]*"""")

internal fun suppressedIssues(
    worktree: String,
    base: String,
): Long {
    val result = "git -C ${worktree.quoted()} diff -U0 $base HEAD -- '*.kt' '*.kts'".exec()
    if (result.status != 0) return 0L
    return countSuppressions(result.output)
}

internal fun countSuppressions(diff: String): Long =
    diff.lines()
        .filter { it.startsWith("+") && !it.startsWith("+++") }
        .flatMap { line -> SUPPRESSION.findAll(line) }
        .sumOf { suppression -> STRING_LITERAL.findAll(suppression.groupValues[1]).count().toLong() }
