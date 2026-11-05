package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.DetektWarningsMetric
import by.overpas.mauth.eval.metrics.InputTokensMetric
import by.overpas.mauth.eval.metrics.LocMetric
import by.overpas.mauth.eval.metrics.OutputTokensMetric
import by.overpas.mauth.eval.metrics.TimeMetric
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

internal suspend fun Array<String>.runEvaluation(): Int =
    parseArguments().fold(
        onSuccess = { arguments ->
            arguments.evaluate()
            0
        },
        onFailure = { exception ->
            printLine(exception.message.orEmpty())
            1
        },
    )

private suspend fun Arguments.evaluate() {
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
        areBranchesKept = areBranchesKept,
    )
    val statusBefore = status(project)
    printRunStart(caseCount = selectedCases.size, reps = reps, logDir = logDir)
    removeEmptyClaudeWorktreeDirs(project)
    val caseResults = AutoCloseable { removeEmptyClaudeWorktreeDirs(project) }
        .use { context(run) { CaseEvaluation().evaluateAll(selectedCases) } }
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
