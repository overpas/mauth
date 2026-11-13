package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.Metric
import okio.Path.Companion.toPath

const val CASE_COLUMN = "Case"

class BaselineEntry(private val valuesByMetricName: Map<String, Long>) {

    operator fun get(metricName: String): Long? =
        valuesByMetricName[metricName]
}

fun readBaseline(
    path: String,
    metrics: List<Metric>,
): Map<String, BaselineEntry> {
    val lines = baselineLines(path)
    val columns = BaselineColumns(
        header = lines.firstOrNull()?.split(",").orEmpty(),
        metrics = metrics,
    )
    if (columns.caseIndex < 0) return emptyMap()
    return lines.drop(1)
        .mapNotNull(columns::entry)
        .toMap()
}

private fun baselineLines(path: String): List<String> {
    val baselinePath = path.toPath()
    if (!systemFileSystem.exists(baselinePath)) return emptyList()
    return runCatching { systemFileSystem.read(baselinePath) { readUtf8() } }
        .getOrNull()
        ?.run { lines().filter { it.isNotBlank() } }
        .orEmpty()
}
