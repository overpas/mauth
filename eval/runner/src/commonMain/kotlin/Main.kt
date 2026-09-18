import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonObject
import metrics.InputTokensMetric
import metrics.Metric
import metrics.OutputTokensMetric
import metrics.TimeMetric
import okio.FileSystem
import okio.Path.Companion.toPath
import kotlin.uuid.Uuid

private const val USAGE_MESSAGE = "usage: runner <golden_set.json> <repetitions> [--baseline]"
private const val BASELINE_FLAG = "--baseline"
private const val BASELINE_FILE_PATH = "baseline.csv"
private const val WORKTREE_PREFIX = "mauth-"
private const val BRANCH_INSTRUCTION = "Name the branch"

private val DENIED_TOOLS = listOf(
    "Edit",
    "Write",
    "NotebookEdit",
)

private val json = Json

private val metrics = listOf(
    TimeMetric(),
    InputTokensMetric(),
    OutputTokensMetric(),
)

private data class Worktree(
    val path: String,
    val branch: String?,
)

fun main(args: Array<String>) {
    val positionalArgs = args.filterNot { it.startsWith("--") }
    val baselineEnabled = BASELINE_FLAG in args
    val goldenSet = positionalArgs.firstOrNull() ?: error(USAGE_MESSAGE)
    val reps = runCatching { positionalArgs[1].toInt() }.getOrNull()?.takeIf { it > 0 }
        ?: error(USAGE_MESSAGE)
    val cases: List<Case> = FileSystem.SYSTEM
        .read(goldenSet.toPath()) {
            readUtf8()
        }
        .let(json::decodeFromString)
    val runId = Uuid.random().toHexString()
    val logDir = "build/eval/claude-logs/$runId"
    val absoluteLogDir = "${"pwd".execOrThrow()}/$logDir"
    val repoRoot = "git rev-parse --show-toplevel".execOrThrow()
    val settings = denySettings(repoRoot)
    val baseline = readBaseline(BASELINE_FILE_PATH, metrics)
    val caseMetricResults = cases.associateWith { case ->
        val outputPath = "$logDir/${case.id}"
        "mkdir -p \"$outputPath\"".execOrThrow()
        val executionOutputs = (1..reps).map { rep ->
            runCase(
                outputFilePath = "$outputPath/$rep.json",
                errorFilePath = "$absoluteLogDir/${case.id}/$rep.stderr.log",
                repoRoot = repoRoot,
                settings = settings,
                rep = rep,
                case = case,
            )
        }
        val succeededOutputs = succeededOutputs(case, executionOutputs)
        metrics.map { metric ->
            metric.evaluate(
                case = case,
                baselineEntriesByCaseId = baseline,
                executionOutputs = succeededOutputs,
            )
        }
    }
    generateReport(
        logDir = logDir,
        metrics = metrics,
        caseMetricResults = caseMetricResults,
        baseline = baselineEnabled,
    )
}

private val JsonObject.isError: Boolean
    get() = (this["is_error"] as? JsonPrimitive)?.booleanOrNull == true

private fun succeededOutputs(case: Case, executionOutputs: List<JsonObject?>): List<JsonObject> {
    val succeeded = executionOutputs.filterNotNull().filterNot(JsonObject::isError)
    val failedCount = executionOutputs.size - succeeded.size
    if (failedCount > 0) {
        println("${case.id}: $failedCount of ${executionOutputs.size} repetitions failed, excluded")
    }
    return succeeded
}

private fun runCase(
    outputFilePath: String,
    errorFilePath: String,
    repoRoot: String,
    settings: String,
    rep: Int,
    case: Case,
): JsonObject? {
    val branch = "${case.id}_$rep"
    val input = "${case.input} $BRANCH_INSTRUCTION $branch."
    val worktreesBefore = worktrees(repoRoot)
    val branchesBefore = branches(repoRoot)
    val statusBefore = status(repoRoot)
    val result = try {
        $$"""
            cd "$$repoRoot" && CLAUDE_CODE_DISABLE_AUTO_MEMORY=1 claude -p "$$input" --output-format json --no-session-persistence --settings '$$settings' < /dev/null 2> "$$errorFilePath"
        """.trimIndent().exec(redirectStderr = false)
    } finally {
        removeBranch(repoRoot, branch, case, rep)
        removeNewWorktrees(repoRoot, worktreesBefore, case, rep)
        reportNewBranches(repoRoot, branchesBefore, case, rep)
        reportDrift(repoRoot, statusBefore, case, rep)
    }
    FileSystem.SYSTEM.write(outputFilePath.toPath()) { writeUtf8(result.output) }
    if (result.status != 0) {
        println("${case.id} rep $rep: the command exited with status ${result.status}, see $errorFilePath")
        return null
    }
    return runCatching { json.parseToJsonElement(result.output).jsonObject }
        .onFailure { println("${case.id} rep $rep: $outputFilePath is not a result object") }
        .getOrNull()
}

private fun denySettings(repoRoot: String): String {
    val rules = DENIED_TOOLS.joinToString(",") { tool -> "\"$tool(//$repoRoot/**)\"" }
    return "{\"permissions\":{\"deny\":[$rules]}}"
}

private fun worktrees(repoRoot: String): List<Worktree> {
    val result = "git -C \"$repoRoot\" worktree list --porcelain".exec()
    if (result.status != 0) return emptyList()
    return result.output.split("\n\n").mapNotNull { record ->
        val lines = record.lines()
        val path = lines.firstOrNull { it.startsWith("worktree ") }
            ?.removePrefix("worktree ")
            ?: return@mapNotNull null
        val branch = lines.firstOrNull { it.startsWith("branch ") }
            ?.removePrefix("branch ")
            ?.removePrefix("refs/heads/")
        Worktree(path = path, branch = branch)
    }
}

private fun removeBranch(repoRoot: String, branch: String, case: Case, rep: Int) {
    val worktreePath = "${repoRoot.parentDir()}/$WORKTREE_PREFIX$branch"
    "git -C \"$repoRoot\" worktree remove --force \"$worktreePath\"".exec()
    val deletion = "git -C \"$repoRoot\" branch -D $branch".exec()
    if (deletion.status == 0) {
        println("${case.id} rep $rep: deleted the branch $branch")
    }
}

private fun removeNewWorktrees(
    repoRoot: String,
    worktreesBefore: List<Worktree>,
    case: Case,
    rep: Int,
) {
    val knownPaths = worktreesBefore.map(Worktree::path).toSet()
    val siblingPrefix = "${repoRoot.parentDir()}/$WORKTREE_PREFIX"
    worktrees(repoRoot)
        .filter { it.path !in knownPaths && it.path.startsWith(siblingPrefix) }
        .forEach { worktree -> removeWorktree(repoRoot, worktree, case, rep) }
    "git -C \"$repoRoot\" worktree prune".exec()
}

private fun removeWorktree(repoRoot: String, worktree: Worktree, case: Case, rep: Int) {
    println("${case.id} rep $rep: removing ${worktree.path}")
    val removal = "git -C \"$repoRoot\" worktree remove --force \"${worktree.path}\"".exec()
    if (removal.status != 0) {
        println("${case.id} rep $rep: ${worktree.path} is not removed: ${removal.output}")
    }
    val branch = worktree.branch ?: return
    val deletion = "git -C \"$repoRoot\" branch -D $branch".exec()
    if (deletion.status != 0) {
        println("${case.id} rep $rep: the branch $branch is not deleted: ${deletion.output}")
    }
}

private fun branches(repoRoot: String): Set<String> {
    val result = "git -C \"$repoRoot\" branch --format='%(refname:short)'".exec()
    if (result.status != 0) return emptySet()
    return result.output.lines().filter { it.isNotBlank() }.toSet()
}

private fun reportNewBranches(
    repoRoot: String,
    branchesBefore: Set<String>,
    case: Case,
    rep: Int,
) {
    val left = branches(repoRoot) - branchesBefore
    if (left.isEmpty()) return
    println("${case.id} rep $rep: the run kept branches, delete them when they are not needed:")
    left.forEach { branch -> println("  git -C \"$repoRoot\" branch -D $branch") }
}

private fun status(repoRoot: String): Set<String> {
    val result = "git -C \"$repoRoot\" status --porcelain".exec()
    if (result.status != 0) return emptySet()
    return result.output.lines().filter { it.isNotBlank() }.toSet()
}

private fun reportDrift(repoRoot: String, statusBefore: Set<String>, case: Case, rep: Int) {
    val drift = status(repoRoot) - statusBefore
    if (drift.isEmpty()) return
    println("${case.id} rep $rep: the repository changed outside a worktree, left as it is:")
    drift.forEach { entry -> println("  $entry") }
}

private fun generateReport(
    logDir: String,
    metrics: List<Metric>,
    caseMetricResults: Map<Case, List<Metric.Result>>,
    baseline: Boolean,
) {
    val outputFilePath = if (baseline) BASELINE_FILE_PATH else "$logDir/report.csv"
    FileSystem.SYSTEM.write(outputFilePath.toPath()) {
        val header = (listOf(CASE_COLUMN) + metrics.map(Any::toString)).joinToString(",")
        writeUtf8("$header\n")
        caseMetricResults.forEach { (case, metricResults) ->
            val line = (listOf(case.id) + metricResults.map(Any::toString)).joinToString(",")
            writeUtf8("$line\n")
        }
    }
}

private fun String.parentDir(): String =
    "dirname \"$this\"".execOrThrow()

private fun String.execOrThrow(): String {
    val result = exec()
    if (result.status != 0) {
        error("Command `$this` failed with status ${result.status}: ${result.output}")
    }
    return result.output
}

data class ExecResult(
    val status: Int,
    val output: String,
)

expect fun String.exec(
    trim: Boolean = true,
    redirectStderr: Boolean = true
): ExecResult
