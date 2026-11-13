package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.Metric

internal class BaselineColumns(
    header: List<String>,
    metrics: List<Metric>,
) {

    private val indicesByMetricName = metrics
        .associate { metric -> metric.name to header.indexOf(metric.name) }
        .filterValues { it >= 0 }

    val caseIndex = header.indexOf(CASE_COLUMN)

    fun entry(line: String): Pair<String, BaselineEntry>? {
        val columns = line.split(",")
        val id = columns.getOrNull(caseIndex)?.takeIf { it.isNotBlank() }
        return id?.let { it to BaselineEntry(metricValues(columns)) }
    }

    private fun metricValues(columns: List<String>): Map<String, Long> =
        indicesByMetricName
            .mapNotNull { (name, index) ->
                columns.getOrNull(index)?.toLongOrNull()?.let { name to it }
            }
            .toMap()
}
