package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.InputTokensMetric
import by.overpas.mauth.eval.metrics.LocMetric
import by.overpas.mauth.eval.metrics.Metric
import by.overpas.mauth.eval.metrics.OutputTokensMetric
import by.overpas.mauth.eval.metrics.TimeMetric
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonObject
import okio.FileSystem
import okio.Path.Companion.toPath
import kotlin.uuid.Uuid

private const val WRITE_BASELINE_FLAG = "--write-baseline"
private const val DEFAULT_OUTPUT_DIR = "build/eval"
private const val SINGLE_REPETITION = 1
private const val DEFAULT_BASELINE_FILE = "baseline.csv"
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
    LocMetric(),
)

fun main(args: Array<String>) {
    val workingDir = "pwd".execOrThrow()
    val project = args.option("project")?.toAbsolutePath(workingDir) ?: usageError()
    val goldenSet = args.option("golden-set")?.toAbsolutePath(workingDir) ?: usageError()
    val caseId = args.option("case")
    val reps = if (caseId == null) {
        args.option("repetitions")?.toIntOrNull()?.takeIf { it > 0 } ?: usageError()
    } else {
        SINGLE_REPETITION
    }
    val outputDir = (args.option("output") ?: "$project/$DEFAULT_OUTPUT_DIR")
        .toAbsolutePath(workingDir)
    val baselineFile = (args.option("baseline") ?: "$outputDir/$DEFAULT_BASELINE_FILE")
        .toAbsolutePath(workingDir)
    val writeBaseline = caseId == null && WRITE_BASELINE_FLAG in args.toSet()
    val cases: List<Case> = FileSystem.SYSTEM
        .read(goldenSet.toPath()) {
            readUtf8()
        }
        .let(json::decodeFromString)
    val selectedCases = caseId
        ?.let { id -> cases.filter { it.id == id }.ifEmpty { unknownCaseError(id, cases) } }
        ?: cases
    val runId = Uuid.random().toHexString()
    val logDir = "$outputDir/claude-logs/$runId"
    val worktreesBefore = worktrees(project)
    val branchesBefore = branches(project)
    val statusBefore = status(project)
    val caseMetricResults = evaluateCases(
        cases = selectedCases,
        project = project,
        settings = denySettings(project),
        logDir = logDir,
        reps = reps,
        baseline = readBaseline(baselineFile, metrics),
    )
    removeNewWorktrees(project, worktreesBefore)
    reportNewBranches(project, branchesBefore)
    reportDrift(project, statusBefore)
    generateReport(
        outputFilePath = if (writeBaseline) baselineFile else "$logDir/report.csv",
        metrics = metrics,
        caseMetricResults = caseMetricResults,
    )
}

private fun evaluateCases(
    cases: List<Case>,
    project: String,
    settings: String,
    logDir: String,
    reps: Int,
    baseline: Map<String, BaselineEntry>,
): Map<Case, List<Metric.Result>> = runBlocking {
    cases
        .map { case ->
            async(Dispatchers.IO) {
                case to evaluateCase(
                    case = case,
                    project = project,
                    settings = settings,
                    logDir = logDir,
                    reps = reps,
                    baseline = baseline,
                )
            }
        }
        .awaitAll()
        .toMap()
}

private fun evaluateCase(
    case: Case,
    project: String,
    settings: String,
    logDir: String,
    reps: Int,
    baseline: Map<String, BaselineEntry>,
): List<Metric.Result> {
    val outputPath = "$logDir/${case.id}"
    "mkdir -p ${outputPath.quoted()}".execOrThrow()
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
    val succeededExecutions = succeededExecutions(case, executionOutputs)
    return metrics.map { metric ->
        metric.evaluate(
            case = case,
            baselineEntriesByCaseId = baseline,
            executions = succeededExecutions,
        )
    }
}

private val JsonObject.isError: Boolean
    get() = (this["is_error"] as? JsonPrimitive)?.booleanOrNull == true

private fun succeededExecutions(
    case: Case,
    executionOutputs: List<Execution?>,
): List<Execution> {
    val succeeded = executionOutputs.filterNotNull().filterNot { it.output.isError }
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
): Execution? {
    val branch = "${case.id}_$rep"
    val input = "${case.input} $BRANCH_INSTRUCTION $branch."
    var loc = 0L
    val result = try {
        $$"""
            cd "$$project" && CLAUDE_CODE_DISABLE_AUTO_MEMORY=1 claude -p "$$input" --output-format json --no-session-persistence --settings '$$settings' < /dev/null 2> "$$errorFilePath"
        """.trimIndent().exec(redirectStderr = false)
    } finally {
        loc = changedLines(project, branch)
        removeCaseWorktrees(project, branch, case, rep)
        removeBranch(project, branch, case, rep)
    }
    FileSystem.SYSTEM.write(outputFilePath.toPath()) { writeUtf8(result.output) }
    if (result.status != 0) {
        println("${case.id} rep $rep: the command exited with status ${result.status}, see $errorFilePath")
        return null
    }
    return runCatching { json.parseToJsonElement(result.output).jsonObject }
        .onFailure { println("${case.id} rep $rep: $outputFilePath is not a result object") }
        .getOrNull()
        ?.let { output -> Execution(output = output, changedLines = loc) }
}
private fun denySettings(project: String): String {
    val rules = DENIED_TOOLS.joinToString(",") { tool -> "$tool(//$project/**)".quoted() }
    return """{"permissions":{"deny":[$rules]}}"""
}
private fun generateReport(
    outputFilePath: String,
    metrics: List<Metric>,
    caseMetricResults: Map<Case, List<Metric.Result>>,
) {
    "mkdir -p ${outputFilePath.parentDir().quoted()}".execOrThrow()
    FileSystem.SYSTEM.write(outputFilePath.toPath()) {
        val header = (listOf(CASE_COLUMN) + metrics.map(Any::toString)).joinToString(",")
        writeUtf8("$header\n")
        caseMetricResults.forEach { (case, metricResults) ->
            val line = (listOf(case.id) + metricResults.map(Any::toString)).joinToString(",")
            writeUtf8("$line\n")
        }
    }
}
