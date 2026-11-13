package by.overpas.mauth.eval

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import okio.Path.Companion.toPath

private val JsonObject.isError: Boolean
    get() = this["is_error"].primitiveOrNull?.booleanOrNull == true

context(run: Run)
internal fun Repetition.measure(): RepetitionResult? {
    val worktree = worktreePath
    return try {
        execute(worktree = worktree)
            ?.let { execution ->
                RepetitionResult(
                    values = run.metrics.map { metric ->
                        metric.measurement(
                            case,
                            number,
                            execution,
                        )
                    },
                    expectation = case.expected?.compare(rep = number, execution = execution),
                )
            }
    } finally {
        val branches = removeClaudeWorktree(project = run.project, path = worktree)
        if (!run.areBranchesKept) {
            deleteNewBranches(
                project = run.project,
                branches = branches,
                branchesBefore = run.branchesBefore,
            )
        }
    }
}

context(run: Run)
private fun Repetition.execute(worktree: String): Execution? {
    val settings = run.settings
    val caseLogDir = run.caseLogDir(case)
    val outputFilePath = "$caseLogDir/$number.jsonl"
    val errorFilePath = "$caseLogDir/$number.stderr.log"
    val input = case.input
    val result = $$"""
        cd "$${run.project}" && CLAUDE_CODE_DISABLE_AUTO_MEMORY=1 claude -p "$$input" --worktree "$$worktreeName" --output-format stream-json --verbose --no-session-persistence --settings '$$settings' < /dev/null 2> "$$errorFilePath"
    """.trimIndent().exec(redirectStderr = false)
    systemFileSystem.write(outputFilePath.toPath()) { writeUtf8(result.output) }
    if (result.status != 0) {
        printLine("$label: the command exited with status ${result.status}, see $errorFilePath")
        return null
    }
    val events = runCatching { result.output.events() }.getOrDefault(emptyList())
    return events.result
        .also { output ->
            if (output == null) {
                printLine(
                    "$label: $outputFilePath has no result object",
                )
            }
        }
        ?.takeUnless { output -> output.isError }
        ?.let { output ->
            Execution(
                output = output,
                events = events,
                worktree = worktree,
                base = forkPoint(worktree, run.base),
            )
        }
}
