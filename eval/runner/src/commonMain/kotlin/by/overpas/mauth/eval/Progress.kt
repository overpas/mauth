package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.Metric
import by.overpas.mauth.eval.metrics.formatDelta

internal sealed interface BaselineState {

    val description: String

    class Updated(path: String) : BaselineState {

        override val description: String =
            "The baseline is updated: $path"
    }

    class Kept(path: String) : BaselineState {

        override val description: String =
            "The baseline is not updated. Add --write-baseline to update $path"
    }

    object KeptForOneCase : BaselineState {

        override val description: String =
            "The baseline is not updated, because --case ignores --write-baseline"
    }
}

internal class CaseProgress(
    case: Case,
    index: Int,
    total: Int,
) {

    private val prefix: String = "[$index/$total] ${case.id}"

    fun start() {
        printLine("$prefix: start")
    }

    fun repStart(
        rep: Int,
        reps: Int,
    ) {
        printLine("$prefix rep $rep/$reps: start")
    }

    fun expectation(
        rep: Int,
        reps: Int,
        result: ExpectationResult,
    ) {
        printLine("$prefix rep $rep/$reps: ${result.description()}")
    }

    fun metrics(
        metrics: List<Metric>,
        results: List<Metric.Result>,
    ) {
        val lines = metrics.zip(results).map { (metric, result) ->
            "  ${metric.name}: ${result.description()}"
        }
        printLine((listOf("$prefix: metrics") + lines).joinToString("\n"))
    }
}

internal expect fun printLine(message: String)

internal fun baselineState(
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

internal fun printRunStart(
    caseCount: Int,
    reps: Int,
    logDir: String,
) {
    printLine("Cases: $caseCount. Repetitions: $reps each. Logs: $logDir")
}

internal fun printRunDone(
    caseCount: Int,
    reps: Int,
) {
    printLine("Done. Cases: $caseCount. Repetitions: ${caseCount * reps}.")
}

internal fun printReport(
    reportPath: String,
    expectationsPath: String?,
    baselineState: BaselineState,
) {
    printLine("Report: $reportPath")
    expectationsPath?.let { path -> printLine("Expectations: $path") }
    printLine(baselineState.description)
}

internal fun Case.reportFailedReps(
    succeeded: Int,
    total: Int,
) {
    val failedCount = total - succeeded
    if (failedCount > 0) {
        printLine("$id: $failedCount of $total repetitions failed, excluded")
    }
}

private fun ExpectationResult.description(): String =
    if (isPassed) {
        "expectations passed"
    } else {
        listOf("skills" to skillsUsed.missing, "files" to filesRead.missing)
            .filter { (_, missing) -> missing.isNotEmpty() }
            .joinToString(
                separator = "; ",
                prefix = "expectations failed, missing ",
            ) { (kind, missing) ->
                "$kind: ${missing.joinToString(", ")}"
            }
    }

private fun Metric.Result.description(): String {
    val value = value?.toString() ?: "n/a"
    val delta = formatDelta(delta)
    return if (delta.isEmpty()) value else "$value ($delta)"
}
