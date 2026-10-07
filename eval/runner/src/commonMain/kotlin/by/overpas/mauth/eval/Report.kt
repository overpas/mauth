package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.Metric
import kotlinx.serialization.json.Json
import okio.Path.Companion.toPath

private val prettyJson = Json { prettyPrint = true }

internal fun generateReport(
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

internal fun writeExpectations(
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
