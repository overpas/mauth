package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.DetektWarningsMetric
import by.overpas.mauth.eval.metrics.InputTokensMetric
import by.overpas.mauth.eval.metrics.LocMetric
import by.overpas.mauth.eval.metrics.Metric
import by.overpas.mauth.eval.metrics.OutputTokensMetric
import by.overpas.mauth.eval.metrics.SuppressedIssuesMetric
import by.overpas.mauth.eval.metrics.TimeMetric
import kotlinx.coroutines.CoroutineDispatcher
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
    DetektWarningsMetric(),
    SuppressedIssuesMetric(),
)

internal fun runEvaluation(args: Array<String>): Int = try {
    evaluate(args)
    0
} catch (exception: UsageException) {
    printLine(exception.message.orEmpty())
    1
}

private fun evaluate(args: Array<String>) {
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
    val isBaselineUpdate = caseId == null && WRITE_BASELINE_FLAG in args.toSet()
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
    val run = Run(
        project = project,
        settings = denySettings(project),
        logDir = logDir,
        reps = reps,
        baseline = readBaseline(baselineFile, metrics),
        caseCount = selectedCases.size,
    )
    val worktreesBefore = worktrees(project)
    val branchesBefore = branches(project)
    val statusBefore = status(project)
    printRunStart(caseCount = selectedCases.size, reps = reps, logDir = logDir)
    val caseMetricResults = evaluateCases(cases = selectedCases, run = run)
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
): BaselineState = when {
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

private class Run(
    val project: String,
    val settings: String,
    val logDir: String,
    val reps: Int,
    val baseline: Map<String, BaselineEntry>,
    private val caseCount: Int,
) {

    val detekt = Detekt(project = project, logDir = logDir)

    fun caseLogDir(case: Case): String = "$logDir/${case.id}"

    fun progress(
        case: Case,
        index: Int,
    ): CaseProgress = CaseProgress(case = case, index = index, total = caseCount)
}

private fun evaluateCase(
    run: Run,
    case: Case,
    index: Int,
): List<Metric.Result> {
    val progress = run.progress(case = case, index = index)
    progress.start()
    "mkdir -p ${run.caseLogDir(case).quoted()}".execOrThrow()
    val executionOutputs = (1..run.reps).map { rep ->
        progress.repStart(rep = rep, reps = run.reps)
        runCase(
            run = run,
            case = case,
            rep = rep,
        )
    }
    val succeededExecutions = succeededExecutions(case, executionOutputs)
    val results = metrics.map { metric ->
        metric.evaluate(
            case = case,
            baselineEntriesByCaseId = run.baseline,
            executions = succeededExecutions,
        )
    }
    progress.metrics(metrics = metrics, results = results)
    return results
}

private fun evaluateCases(
    cases: List<Case>,
    run: Run,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
): Map<Case, List<Metric.Result>> = runBlocking {
    cases
        .mapIndexed { index, case ->
            async(dispatcher) {
                case to evaluateCase(run = run, case = case, index = index + 1)
            }
        }
        .awaitAll()
        .toMap()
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
        printLine("${case.id}: $failedCount of ${executionOutputs.size} repetitions failed, excluded")
    }
    return succeeded
}

private fun runCase(
    run: Run,
    case: Case,
    rep: Int,
): Execution? {
    val project = run.project
    val settings = run.settings
    val outputFilePath = "${run.caseLogDir(case)}/$rep.json"
    val errorFilePath = "${run.caseLogDir(case)}/$rep.stderr.log"
    val label = "${case.id} rep $rep"
    val branch = "${case.id}_$rep"
    val input = "${case.input} $BRANCH_INSTRUCTION $branch."
    val result = runCatching {
        $$"""
            cd "$$project" && CLAUDE_CODE_DISABLE_AUTO_MEMORY=1 claude -p "$$input" --output-format json --no-session-persistence --settings '$$settings' < /dev/null 2> "$$errorFilePath"
        """.trimIndent().exec(redirectStderr = false)
    }
    val measures = measureBranch(run = run, branch = branch, label = label)
    val commandResult = result.getOrThrow()
    systemFileSystem.write(outputFilePath.toPath()) { writeUtf8(commandResult.output) }
    if (commandResult.status != 0) {
        printLine("$label: the command exited with status ${commandResult.status}, see $errorFilePath")
        return null
    }
    return runCatching { json.parseToJsonElement(commandResult.output).jsonObject }
        .onFailure { printLine("$label: $outputFilePath is not a result object") }
        .getOrNull()
        ?.let { resultObject -> measures.execution(resultObject) }
}

private class BranchMeasures(
    val changedLines: Long,
    val detektWarnings: Long?,
    val suppressedIssues: Long,
) {

    fun execution(output: JsonObject): Execution = Execution(
        output = output,
        changedLines = changedLines,
        detektWarnings = detektWarnings,
        suppressedIssues = suppressedIssues,
    )
}

private fun measureBranch(
    run: Run,
    branch: String,
    label: String,
): BranchMeasures {
    val project = run.project
    val changedLines = changedLines(project, branch)
    val suppressedIssues = suppressedIssues(project, branch)
    removeCaseWorktrees(project, branch, label)
    return try {
        BranchMeasures(
            changedLines = changedLines,
            detektWarnings = run.detekt.addedIssues(branch),
            suppressedIssues = suppressedIssues,
        )
    } finally {
        removeBranch(project, branch, label)
    }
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
    systemFileSystem.write(outputFilePath.toPath()) {
        val header = (listOf(CASE_COLUMN) + metrics.map(Any::toString)).joinToString(",")
        writeUtf8("$header\n")
        caseMetricResults.forEach { (case, metricResults) ->
            val line = (listOf(case.id) + metricResults.map(Any::toString)).joinToString(",")
            writeUtf8("$line\n")
        }
    }
}
