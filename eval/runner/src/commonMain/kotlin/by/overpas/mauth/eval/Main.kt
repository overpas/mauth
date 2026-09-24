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

private val DENIED_TOOLS = listOf(
    "Edit",
    "Write",
    "NotebookEdit",
)

private val json = Json

private fun metrics(detekt: Detekt): List<Metric> = listOf(
    TimeMetric(),
    InputTokensMetric(),
    OutputTokensMetric(),
    LocMetric(),
    DetektWarningsMetric(detekt),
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
    val detekt = Detekt(project = project, logDir = logDir)
    val metrics = metrics(detekt)
    val run = Run(
        project = project,
        logDir = logDir,
        reps = reps,
        baseline = readBaseline(baselineFile, metrics),
        metrics = metrics,
        caseCount = selectedCases.size,
    )
    val worktreesBefore = worktrees(project)
    val branchesBefore = branches(project)
    val statusBefore = status(project)
    printRunStart(caseCount = selectedCases.size, reps = reps, logDir = logDir)
    val caseMetricResults = try {
        evaluateCases(cases = selectedCases, run = run)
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
    val logDir: String,
    val reps: Int,
    val baseline: Map<String, BaselineEntry>,
    val metrics: List<Metric>,
    private val caseCount: Int,
) {

    val settings = denySettings(project)

    val base = headCommit(project)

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
    val repValues = (1..run.reps).mapNotNull { rep ->
        progress.repStart(rep = rep, reps = run.reps)
        runCase(run = run, repetition = Repetition(case = case, number = rep))
    }
    reportFailedReps(case = case, succeeded = repValues.size, total = run.reps)
    val results = run.metrics.mapIndexed { metricIndex, metric ->
        metric.evaluate(
            case = case,
            baselineEntriesByCaseId = run.baseline,
            values = repValues.mapNotNull { values -> values[metricIndex] },
        )
    }
    progress.metrics(metrics = run.metrics, results = results)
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

private fun reportFailedReps(
    case: Case,
    succeeded: Int,
    total: Int,
) {
    val failedCount = total - succeeded
    if (failedCount > 0) {
        printLine("${case.id}: $failedCount of $total repetitions failed, excluded")
    }
}

private data class Repetition(
    val case: Case,
    val number: Int,
) {

    val label: String = "${case.id} rep $number"

    val branch: String = "${case.id}_$number"
}

private fun runCase(
    run: Run,
    repetition: Repetition,
): List<Long?>? {
    val project = run.project
    val worktree = addWorktree(project = project, branch = repetition.branch, base = run.base)
    return try {
        execute(run = run, repetition = repetition, worktree = worktree)
            ?.let { execution ->
                run.metrics.map { metric -> metric.measurement(repetition.case, repetition.number, execution) }
            }
    } finally {
        removeBranch(project, repetition.branch, repetition.label)
    }
}

private fun execute(
    run: Run,
    repetition: Repetition,
    worktree: String,
): Execution? {
    val settings = run.settings
    val caseLogDir = run.caseLogDir(repetition.case)
    val outputFilePath = "$caseLogDir/${repetition.number}.json"
    val errorFilePath = "$caseLogDir/${repetition.number}.stderr.log"
    val label = repetition.label
    val input = repetition.case.input
    val instruction = worktreeInstruction(repetition.branch)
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
