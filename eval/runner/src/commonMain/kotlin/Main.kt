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
import kotlin.system.exitProcess
import kotlin.uuid.Uuid

private const val USAGE_MESSAGE =
    "usage: runner --project <dir> --golden-set <file> --repetitions <n> " +
        "[--output <dir>] [--baseline <file>] [--write-baseline]"
private const val WRITE_BASELINE_FLAG = "--write-baseline"
private const val DEFAULT_OUTPUT_DIR = "build/eval"
private const val DEFAULT_BASELINE_FILE = "baseline.csv"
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
    val workingDir = "pwd".execOrThrow()
    val project = args.option("project")?.toAbsolutePath(workingDir) ?: usageError()
    val goldenSet = args.option("golden-set")?.toAbsolutePath(workingDir) ?: usageError()
    val reps = args.option("repetitions")?.toIntOrNull()?.takeIf { it > 0 } ?: usageError()
    val outputDir = (args.option("output") ?: "$project/$DEFAULT_OUTPUT_DIR")
        .toAbsolutePath(workingDir)
    val baselineFile = (args.option("baseline") ?: "$outputDir/$DEFAULT_BASELINE_FILE")
        .toAbsolutePath(workingDir)
    val writeBaseline = WRITE_BASELINE_FLAG in args
    val cases: List<Case> = FileSystem.SYSTEM
        .read(goldenSet.toPath()) {
            readUtf8()
        }
        .let(json::decodeFromString)
    val runId = Uuid.random().toHexString()
    val logDir = "$outputDir/claude-logs/$runId"
    val settings = denySettings(project)
    val baseline = readBaseline(baselineFile, metrics)
    val caseMetricResults = cases.associateWith { case ->
        val outputPath = "$logDir/${case.id}"
        "mkdir -p \"$outputPath\"".execOrThrow()
        val executionOutputs = (1..reps).map { rep ->
            runCase(
                outputFilePath = "$outputPath/$rep.json",
                errorFilePath = "$outputPath/$rep.stderr.log",
                project = project,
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
        outputFilePath = if (writeBaseline) baselineFile else "$logDir/report.csv",
        metrics = metrics,
        caseMetricResults = caseMetricResults,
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
    project: String,
    settings: String,
    rep: Int,
    case: Case,
): JsonObject? {
    val branch = "${case.id}_$rep"
    val input = "${case.input} $BRANCH_INSTRUCTION $branch."
    val worktreesBefore = worktrees(project)
    val branchesBefore = branches(project)
    val statusBefore = status(project)
    val result = try {
        $$"""
            cd "$$project" && CLAUDE_CODE_DISABLE_AUTO_MEMORY=1 claude -p "$$input" --output-format json --no-session-persistence --settings '$$settings' < /dev/null 2> "$$errorFilePath"
        """.trimIndent().exec(redirectStderr = false)
    } finally {
        removeBranch(project, branch, case, rep)
        removeNewWorktrees(project, worktreesBefore, case, rep)
        reportNewBranches(project, branchesBefore, case, rep)
        reportDrift(project, statusBefore, case, rep)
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

private fun denySettings(project: String): String {
    val rules = DENIED_TOOLS.joinToString(",") { tool -> "\"$tool(//$project/**)\"" }
    return "{\"permissions\":{\"deny\":[$rules]}}"
}

private fun worktrees(project: String): List<Worktree> {
    val result = "git -C \"$project\" worktree list --porcelain".exec()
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

private fun removeBranch(project: String, branch: String, case: Case, rep: Int) {
    val worktreePath = "${project.parentDir()}/$WORKTREE_PREFIX$branch"
    "git -C \"$project\" worktree remove --force \"$worktreePath\"".exec()
    val deletion = "git -C \"$project\" branch -D $branch".exec()
    if (deletion.status == 0) {
        println("${case.id} rep $rep: deleted the branch $branch")
    }
}

private fun removeNewWorktrees(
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
    "git -C \"$project\" worktree prune".exec()
}

private fun removeWorktree(project: String, worktree: Worktree, case: Case, rep: Int) {
    println("${case.id} rep $rep: removing ${worktree.path}")
    val removal = "git -C \"$project\" worktree remove --force \"${worktree.path}\"".exec()
    if (removal.status != 0) {
        println("${case.id} rep $rep: ${worktree.path} is not removed: ${removal.output}")
    }
    val branch = worktree.branch ?: return
    val deletion = "git -C \"$project\" branch -D $branch".exec()
    if (deletion.status != 0) {
        println("${case.id} rep $rep: the branch $branch is not deleted: ${deletion.output}")
    }
}

private fun branches(project: String): Set<String> {
    val result = "git -C \"$project\" branch --format='%(refname:short)'".exec()
    if (result.status != 0) return emptySet()
    return result.output.lines().filter { it.isNotBlank() }.toSet()
}

private fun reportNewBranches(
    project: String,
    branchesBefore: Set<String>,
    case: Case,
    rep: Int,
) {
    val left = branches(project) - branchesBefore
    if (left.isEmpty()) return
    println("${case.id} rep $rep: the run kept branches, delete them when they are not needed:")
    left.forEach { branch -> println("  git -C \"$project\" branch -D $branch") }
}

private fun status(project: String): Set<String> {
    val result = "git -C \"$project\" status --porcelain".exec()
    if (result.status != 0) return emptySet()
    return result.output.lines().filter { it.isNotBlank() }.toSet()
}

private fun reportDrift(project: String, statusBefore: Set<String>, case: Case, rep: Int) {
    val drift = status(project) - statusBefore
    if (drift.isEmpty()) return
    println("${case.id} rep $rep: the repository changed outside a worktree, left as it is:")
    drift.forEach { entry -> println("  $entry") }
}

private fun generateReport(
    outputFilePath: String,
    metrics: List<Metric>,
    caseMetricResults: Map<Case, List<Metric.Result>>,
) {
    "mkdir -p \"${outputFilePath.parentDir()}\"".execOrThrow()
    FileSystem.SYSTEM.write(outputFilePath.toPath()) {
        val header = (listOf(CASE_COLUMN) + metrics.map(Any::toString)).joinToString(",")
        writeUtf8("$header\n")
        caseMetricResults.forEach { (case, metricResults) ->
            val line = (listOf(case.id) + metricResults.map(Any::toString)).joinToString(",")
            writeUtf8("$line\n")
        }
    }
}

private fun usageError(): Nothing {
    println(USAGE_MESSAGE)
    exitProcess(1)
}

private fun Array<String>.option(name: String): String? {
    val index = indexOf("--$name")
    if (index < 0 || index + 1 >= size) return null
    return this[index + 1].takeUnless { it.startsWith("--") }
}

private fun String.toAbsolutePath(workingDir: String): String =
    if (startsWith("/")) this else "$workingDir/$this"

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
