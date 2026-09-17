import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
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
private const val WORKSPACES_DIR_PREFIX = "mauth-eval"
private const val WORKSPACE_REPO_DIR = "repo"

private val LOCAL_PROPERTIES_PATHS = listOf(
    "local.properties",
    "eval/sample/local.properties",
)

private val json = Json

private val metrics = listOf(
    TimeMetric(),
    InputTokensMetric(),
    OutputTokensMetric(),
)

private data class SourceRepo(
    val root: String,
    val commit: String,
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
    val sourceRepo = SourceRepo(
        root = "git rev-parse --show-toplevel".execOrThrow(),
        commit = "git rev-parse HEAD".execOrThrow(),
    )
    val workspacesDir = "${sourceRepo.root.parentDir()}/$WORKSPACES_DIR_PREFIX-$runId"
    "mkdir -p \"$workspacesDir\"".execOrThrow()
    val baseline = readBaseline(BASELINE_FILE_PATH, metrics)
    try {
        runBlocking {
            withContext(Dispatchers.IO) {
                val caseMetricResults = cases.associateWith { case ->
                    val outputPath = "$logDir/${case.id}"
                    "mkdir -p \"$outputPath\"".execOrThrow()
                    val executionOutputs = (1..reps)
                        .map { rep ->
                            async {
                                runCase(
                                    outputFilePath = "$outputPath/$rep.json",
                                    errorFilePath = "$absoluteLogDir/${case.id}/$rep.stderr.log",
                                    workspacePath = "$workspacesDir/${case.id}_$rep",
                                    branch = "${case.id}_$rep",
                                    rep = rep,
                                    sourceRepo = sourceRepo,
                                    case = case,
                                )
                            }
                        }
                        .awaitAll()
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
        }
    } finally {
        "rm -rf \"$workspacesDir\"".exec()
    }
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
    workspacePath: String,
    branch: String,
    rep: Int,
    sourceRepo: SourceRepo,
    case: Case,
): JsonObject? {
    val repoPath = "$workspacePath/$WORKSPACE_REPO_DIR"
    val result = try {
        if (!createWorkspace(repoPath, branch, sourceRepo)) return null
        $$"""
            cd "$$repoPath" && CLAUDE_CODE_DISABLE_AUTO_MEMORY=1 claude -p "$${case.input}" --output-format json --no-session-persistence 2> "$$errorFilePath"
        """.trimIndent().exec(redirectStderr = false)
    } finally {
        "rm -rf \"$workspacePath\"".exec()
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

private fun createWorkspace(repoPath: String, branch: String, sourceRepo: SourceRepo): Boolean {
    val steps = listOf(
        "git clone --quiet \"${sourceRepo.root}\" \"$repoPath\"",
        "git -C \"$repoPath\" remote remove origin",
        "git -C \"$repoPath\" checkout --quiet -B $branch ${sourceRepo.commit}",
    )
    steps.forEach { step ->
        val result = step.exec()
        if (result.status != 0) {
            println("$branch: `$step` failed with status ${result.status}: ${result.output}")
            return false
        }
    }
    copyLocalProperties(repoPath, sourceRepo)
    return true
}

private fun copyLocalProperties(repoPath: String, sourceRepo: SourceRepo) {
    LOCAL_PROPERTIES_PATHS.forEach { path ->
        val sourcePath = "${sourceRepo.root}/$path"
        val result = "cp \"$sourcePath\" \"$repoPath/$path\"".exec()
        if (result.status != 0) {
            println("$sourcePath is not copied into the workspace: ${result.output}")
        }
    }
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
