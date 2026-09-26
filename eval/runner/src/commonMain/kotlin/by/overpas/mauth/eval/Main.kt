package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.DetektWarningsMetric
import by.overpas.mauth.eval.metrics.InputTokensMetric
import by.overpas.mauth.eval.metrics.LocMetric
import by.overpas.mauth.eval.metrics.Metric
import by.overpas.mauth.eval.metrics.OutputTokensMetric
import by.overpas.mauth.eval.metrics.SuppressedIssuesMetric
import by.overpas.mauth.eval.metrics.TimeMetric
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonObject
import okio.Path.Companion.toPath
import kotlin.uuid.Uuid

private const val WRITE_BASELINE_FLAG = "--write-baseline"
private const val DEFAULT_OUTPUT_DIR = "build/eval"
private const val SINGLE_REPETITION = 1
private const val DEFAULT_BASELINE_FILE = "baseline.csv"

private val DENIED_TOOLS = listOf(
    "Edit",
    "Write",
    "NotebookEdit",
)

private val json = Json

private fun metrics(detekt: Detekt): List<Metric> =
    listOf(
        TimeMetric(),
        InputTokensMetric(),
        OutputTokensMetric(),
        LocMetric(),
        DetektWarningsMetric(detekt),
        SuppressedIssuesMetric(),
    )

internal suspend fun Array<String>.runEvaluation(): Int =
    try {
        evaluate()
        0
    } catch (exception: UsageException) {
        printLine(exception.message.orEmpty())
        1
    }

private suspend fun Array<String>.evaluate() {
    val workingDir = "pwd".execOrThrow()
    val project = option("project")?.toAbsolutePath(workingDir) ?: usageError()
    val goldenSet = option("golden-set")?.toAbsolutePath(workingDir) ?: usageError()
    val caseId = option("case")
    val reps = if (caseId == null) {
        option("repetitions")?.toIntOrNull()?.takeIf { it > 0 } ?: usageError()
    } else {
        SINGLE_REPETITION
    }
    val outputDir = (option("output") ?: "$project/$DEFAULT_OUTPUT_DIR")
        .toAbsolutePath(workingDir)
    val baselineFile = (option("baseline") ?: "$outputDir/$DEFAULT_BASELINE_FILE")
        .toAbsolutePath(workingDir)
    val isBaselineUpdate = caseId == null && WRITE_BASELINE_FLAG in toSet()
    val cases: List<Case> = systemFileSystem
        .read(goldenSet.toPath()) {
            readUtf8()
        }
        .let(json::decodeFromString)
    val selectedCases = caseId
        ?.let { id -> cases.filter { it.id == id }.ifEmpty { unknownCaseError(id, cases) } }
        ?: cases
    val runId = Uuid.random().toHexString()
    val logDir = "$outputDir/claude-logs/$runId"
    val detekt = Detekt(project = project, logDir = logDir)
    val metrics = metrics(detekt)
    val run = Run(
        project = project,
        logDir = logDir,
        reps = reps,
        baseline = readBaseline(baselineFile, metrics),
        metrics = metrics,
    )
    val worktreesBefore = worktrees(project)
    val branchesBefore = branches(project)
    val statusBefore = status(project)
    printRunStart(caseCount = selectedCases.size, reps = reps, logDir = logDir)
    val caseMetricResults = try {
        with(run) { selectedCases.evaluateAll() }
    } finally {
        detekt.close()
    }
    removeNewWorktrees(project, worktreesBefore)
    reportNewBranches(project, branchesBefore)
    reportDrift(project, statusBefore)
    val reportPath = if (isBaselineUpdate) baselineFile else "$logDir/report.csv"
    generateReport(
        outputFilePath = reportPath,
        metrics = metrics,
        caseMetricResults = caseMetricResults,
    )
    printRunDone(caseCount = selectedCases.size, reps = reps)
    printReport(
        reportPath = reportPath,
        baselineState = baselineState(
            writeBaseline = isBaselineUpdate,
            caseId = caseId,
            baselinePath = baselineFile,
        ),
    )
}

private fun baselineState(
    writeBaseline: Boolean,
    caseId: String?,
    baselinePath: String,
): BaselineState =
    when {
        writeBaseline -> {
            BaselineState.Updated(baselinePath)
        }

        caseId != null -> {
            BaselineState.KeptForOneCase
        }

        else -> {
            BaselineState.Kept(baselinePath)
        }
    }

context(run: Run)
private fun Case.evaluate(
    index: Int,
    total: Int,
): List<Metric.Result> {
    val progress = CaseProgress(case = this, index = index, total = total)
    progress.start()
    "mkdir -p ${run.caseLogDir(this).quoted()}".execOrThrow()
    val repValues = (1..run.reps).mapNotNull { rep ->
        progress.repStart(rep = rep, reps = run.reps)
        Repetition(case = this, number = rep).measure()
    }
    reportFailedReps(succeeded = repValues.size, total = run.reps)
    val results = run.metrics.mapIndexed { metricIndex, metric ->
        metric.evaluate(
            case = this,
            baselineEntriesByCaseId = run.baseline,
            values = repValues.mapNotNull { values -> values[metricIndex] },
        )
    }
    progress.metrics(metrics = run.metrics, results = results)
    return results
}

context(run: Run)
private suspend fun List<Case>.evaluateAll(): Map<Case, List<Metric.Result>> =
    coroutineScope {
        mapIndexed { index, case ->
            async(run.dispatcher) {
                case to case.evaluate(index = index + 1, total = size)
            }
        }
            .awaitAll()
            .toMap()
    }

private val JsonObject.isError: Boolean
    get() = (this["is_error"] as? JsonPrimitive)?.booleanOrNull == true

private fun Case.reportFailedReps(
    succeeded: Int,
    total: Int,
) {
    val failedCount = total - succeeded
    if (failedCount > 0) {
        printLine("$id: $failedCount of $total repetitions failed, excluded")
    }
}

context(run: Run)
private fun Repetition.measure(): List<Long?>? {
    val project = run.project
    val worktree = addWorktree(project = project, branch = branch, base = run.base)
    return try {
        execute(worktree = worktree)
            ?.let { execution ->
                run.metrics.map { metric -> metric.measurement(case, number, execution) }
            }
    } finally {
        removeBranch(project, branch, label)
    }
}

context(run: Run)
private fun Repetition.execute(worktree: String): Execution? {
    val settings = run.settings
    val caseLogDir = run.caseLogDir(case)
    val outputFilePath = "$caseLogDir/$number.json"
    val errorFilePath = "$caseLogDir/$number.stderr.log"
    val input = case.input
    val instruction = worktreeInstruction(branch)
    val result = $$"""
        cd "$$worktree" && CLAUDE_CODE_DISABLE_AUTO_MEMORY=1 claude -p "$$input" --append-system-prompt "$$instruction" --output-format json --no-session-persistence --settings '$$settings' < /dev/null 2> "$$errorFilePath"
    """.trimIndent().exec(redirectStderr = false)
    systemFileSystem.write(outputFilePath.toPath()) { writeUtf8(result.output) }
    if (result.status != 0) {
        printLine("$label: the command exited with status ${result.status}, see $errorFilePath")
        return null
    }
    return runCatching { json.parseToJsonElement(result.output).jsonObject }
        .onFailure { printLine("$label: $outputFilePath is not a result object") }
        .getOrNull()
        ?.takeUnless { output -> output.isError }
        ?.let { output -> Execution(output = output, worktree = worktree, base = run.base) }
}

private fun worktreeInstruction(branch: String): String =
    "The current directory is a git worktree on the branch $branch. It is made for this task. " +
        "Do the work and commit in it. Do not create, switch or remove worktrees or branches."

internal fun denySettings(project: String): String {
    val rules = DENIED_TOOLS.joinToString(",") { tool -> "$tool(//$project/**)".quoted() }
    return """{"permissions":{"deny":[$rules]}}"""
}

private fun generateReport(
    outputFilePath: String,
    metrics: List<Metric>,
    caseMetricResults: Map<Case, List<Metric.Result>>,
) {
    "mkdir -p ${outputFilePath.parentDir().quoted()}".execOrThrow()
    systemFileSystem.write(outputFilePath.toPath()) {
        val header = (listOf(CASE_COLUMN) + metrics.map(Any::toString)).joinToString(",")
        writeUtf8("$header\n")
        caseMetricResults.forEach { (case, metricResults) ->
            val line = (listOf(case.id) + metricResults.map(Any::toString)).joinToString(",")
            writeUtf8("$line\n")
        }
    }
}
