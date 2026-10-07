package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.DetektWarningsMetric
import by.overpas.mauth.eval.metrics.InputTokensMetric
import by.overpas.mauth.eval.metrics.LocMetric
import by.overpas.mauth.eval.metrics.OutputTokensMetric
import by.overpas.mauth.eval.metrics.TimeMetric
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json
import okio.Path.Companion.toPath
import kotlin.time.Clock

private const val WRITE_BASELINE_FLAG = "--write-baseline"
private const val KEEP_BRANCHES_FLAG = "--keep-branches"
private const val DEFAULT_OUTPUT_DIR = "build/eval"
private const val SINGLE_REPETITION = 1
private const val DEFAULT_BASELINE_FILE = "baseline.csv"

private val json = Json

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
    val metrics = listOf(
        TimeMetric(),
        InputTokensMetric(),
        OutputTokensMetric(),
        LocMetric(),
        DetektWarningsMetric(Detekt(logDir = logDir)),
    )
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
