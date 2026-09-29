package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.DetektWarningsMetric
import by.overpas.mauth.eval.metrics.InputTokensMetric
import by.overpas.mauth.eval.metrics.LocMetric
import by.overpas.mauth.eval.metrics.Metric
import by.overpas.mauth.eval.metrics.OutputTokensMetric
import by.overpas.mauth.eval.metrics.TimeMetric
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import okio.Path.Companion.toPath
import kotlin.time.Clock

private const val WRITE_BASELINE_FLAG = "--write-baseline"
private const val KEEP_BRANCHES_FLAG = "--keep-branches"
private const val DEFAULT_OUTPUT_DIR = "build/eval"
private const val SINGLE_REPETITION = 1
private const val DEFAULT_BASELINE_FILE = "baseline.csv"

private val json = Json

private val prettyJson = Json { prettyPrint = true }

private data class CaseResult(
    val metrics: List<Metric.Result>,
    val expectations: List<ExpectationResult>,
)

private fun metrics(detekt: Detekt): List<Metric> =
    listOf(
        TimeMetric(),
        InputTokensMetric(),
        OutputTokensMetric(),
        LocMetric(),
        DetektWarningsMetric(detekt),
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
    val runId = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).toRunId()
    val logDir = "$outputDir/claude-logs/$runId"
    val detekt = Detekt(logDir = logDir)
    val metrics = metrics(detekt)
    val run = Run(
        project = project,
        logDir = logDir,
        reps = reps,
        baseline = readBaseline(baselineFile, metrics),
        metrics = metrics,
        areBranchesKept = KEEP_BRANCHES_FLAG in toSet(),
    )
    val statusBefore = status(project)
    printRunStart(caseCount = selectedCases.size, reps = reps, logDir = logDir)
    removeEmptyClaudeWorktreeDirs(project)
    val caseResults = try {
        with(run) { selectedCases.evaluateAll() }
    } finally {
        removeEmptyClaudeWorktreeDirs(project)
    }
    pruneWorktrees(project)
    reportNewBranches(project, run.branchesBefore)
    reportDrift(project, statusBefore)
    val reportPath = if (isBaselineUpdate) baselineFile else "$logDir/report.csv"
    generateReport(
        outputFilePath = reportPath,
        metrics = metrics,
        caseMetricResults = caseResults.mapValues { (_, result) -> result.metrics },
    )
    val expectationsPath = writeExpectations(
        outputFilePath = "$logDir/expectations.json",
        caseResults = caseResults,
    )
    printRunDone(caseCount = selectedCases.size, reps = reps)
    printReport(
        reportPath = reportPath,
        expectationsPath = expectationsPath,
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
): CaseResult {
    val progress = CaseProgress(case = this, index = index, total = total)
    progress.start()
    "mkdir -p ${run.caseLogDir(this).quoted()}".execOrThrow()
    val repResults = (1..run.reps).mapNotNull { rep ->
        progress.repStart(rep = rep, reps = run.reps)
        Repetition(case = this, number = rep)
            .measure()
            ?.also { result ->
                result.expectation?.let { expectation ->
                    progress.expectation(rep = rep, reps = run.reps, result = expectation)
                }
            }
    }
    reportFailedReps(succeeded = repResults.size, total = run.reps)
    val results = run.metrics.mapIndexed { metricIndex, metric ->
        metric.evaluate(
            case = this,
            baselineEntriesByCaseId = run.baseline,
            values = repResults.mapNotNull { result -> result.values[metricIndex] },
        )
    }
    progress.metrics(metrics = run.metrics, results = results)
    return CaseResult(
        metrics = results,
        expectations = repResults.mapNotNull { result -> result.expectation },
    )
}

context(run: Run)
private suspend fun List<Case>.evaluateAll(dispatcher: CoroutineDispatcher = Dispatchers.IO): Map<Case, CaseResult> =
    coroutineScope {
        mapIndexed { index, case ->
            async(dispatcher) {
                case to case.evaluate(index = index + 1, total = size)
            }
        }
            .awaitAll()
            .toMap()
    }

private val JsonObject.isError: Boolean
    get() = this["is_error"].primitiveOrNull?.booleanOrNull == true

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
private fun Repetition.measure(): RepetitionResult? {
    val worktree = run.worktreePath(this)
    return try {
        execute(worktree = worktree)
            ?.let { execution ->
                RepetitionResult(
                    values = run.metrics.map { metric -> metric.measurement(case, number, execution) },
                    expectation = case.expected?.compare(rep = number, execution = execution),
                )
            }
    } finally {
        val branches = removeClaudeWorktree(project = run.project, path = worktree)
        if (!run.areBranchesKept) {
            deleteNewBranches(project = run.project, branches = branches, branchesBefore = run.branchesBefore)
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
        cd "$${run.project}" && CLAUDE_CODE_DISABLE_AUTO_MEMORY=1 claude -p "$$input" --worktree "$${run.worktreeName(
        this,
    )}" --output-format stream-json --verbose --no-session-persistence --settings '$$settings' < /dev/null 2> "$$errorFilePath"
    """.trimIndent().exec(redirectStderr = false)
    systemFileSystem.write(outputFilePath.toPath()) { writeUtf8(result.output) }
    if (result.status != 0) {
        printLine("$label: the command exited with status ${result.status}, see $errorFilePath")
        return null
    }
    val events = runCatching { result.output.events() }.getOrDefault(emptyList())
    return events.result
        .also { output -> if (output == null) printLine("$label: $outputFilePath has no result object") }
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

private fun writeExpectations(
    outputFilePath: String,
    caseResults: Map<Case, CaseResult>,
): String? {
    val expectationsByCaseId = caseResults
        .filterKeys { case -> case.expected != null }
        .entries
        .associate { (case, result) -> case.id to result.expectations }
    if (expectationsByCaseId.isEmpty()) return null
    systemFileSystem.write(outputFilePath.toPath()) {
        writeUtf8(prettyJson.encodeToString(expectationsByCaseId))
    }
    return outputFilePath
}
