package metrics

import BaselineEntry
import Case
import kotlinx.serialization.json.JsonObject

class OutputTokensMetric : Metric, PrintableMetric() {

    override val name: String =
        "Output Tokens"

    override val measurement: Measurement =
        OutputTokensMeasurement()

    override fun evaluate(
        case: Case,
        baselineEntriesByCaseId: Map<String, BaselineEntry>,
        executionOutputs: List<JsonObject>,
    ): Metric.Result {
        val baselineEntry = baselineEntriesByCaseId[case.id]
        val values = executionOutputs.mapIndexed { i, output -> measurement(case, i + 1, output) }
        val avgValue = values.average().toLong()
        val delta = baselineEntry?.let { entry ->
            if (entry.outputTokens != 0L) {
                (avgValue - entry.outputTokens).toFloat() / entry.outputTokens
            } else {
                null
            }
        }
        return Metric.Result(
            value = avgValue,
            delta = delta,
        )
    }
}
