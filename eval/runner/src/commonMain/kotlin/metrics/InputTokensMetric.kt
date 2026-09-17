package metrics

import BaselineEntry
import Case
import kotlinx.serialization.json.JsonObject

class InputTokensMetric : Metric, PrintableMetric() {

    override val name: String =
        "Input tokens"

    override val measurement: Measurement =
        InputTokensMeasurement()

    override fun evaluate(
        case: Case,
        baselineEntriesByCaseId: Map<String, BaselineEntry>,
        executionOutputs: List<JsonObject>,
    ): Metric.Result {
        val baselineEntry = baselineEntriesByCaseId[case.id]
        val values = executionOutputs.mapIndexed { i, output -> measurement(case, i + 1, output) }
        val avgValue = values.average().toLong()
        val delta = baselineEntry?.let { entry ->
            if (entry.inputTokens != 0L) {
                (avgValue - entry.inputTokens).toFloat() / entry.inputTokens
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
