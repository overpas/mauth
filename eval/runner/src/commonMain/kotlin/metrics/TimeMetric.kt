package metrics

import BaselineEntry
import Case
import kotlinx.serialization.json.JsonObject

class TimeMetric : Metric, PrintableMetric() {

    override val name: String =
        "Time (ms)"

    override val measurement: Measurement =
        TimeMeasurement()

    override fun evaluate(
        case: Case,
        baselineEntriesByCaseId: Map<String, BaselineEntry>,
        executionOutputs: List<JsonObject>
    ): Metric.Result {
        val baselineEntry = baselineEntriesByCaseId[case.id]
        val values = executionOutputs.mapIndexed { i, output -> measurement(case, i + 1, output) }
        val avgValue = values.average().toLong()
        val delta = baselineEntry?.let { entry ->
            if (entry.time != 0L) {
                (avgValue - entry.time).toFloat() / entry.time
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
