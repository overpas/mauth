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
    val header = lines.firstOrNull()?.split(",").orEmpty()
    val caseIndex = header.indexOf(CASE_COLUMN)
    val indicesByMetricName = metrics
        .associate { metric -> metric.name to header.indexOf(metric.name) }
        .filterValues { it >= 0 }
    if (caseIndex < 0) return emptyMap()
    return lines.drop(1)
        .mapNotNull { line -> baselineEntry(line, caseIndex, indicesByMetricName) }
        .toMap()
}

private fun baselineEntry(
    line: String,
    caseIndex: Int,
    indicesByMetricName: Map<String, Int>,
): Pair<String, BaselineEntry>? {
    val columns = line.split(",")
    val id = columns.getOrNull(caseIndex)?.takeIf { it.isNotBlank() }
    return id?.let { it to BaselineEntry(metricValues(columns, indicesByMetricName)) }
}

private fun metricValues(
    columns: List<String>,
    indicesByMetricName: Map<String, Int>,
): Map<String, Long> =
    indicesByMetricName
        .mapNotNull { (name, index) -> columns.getOrNull(index)?.toLongOrNull()?.let { name to it } }
        .toMap()

private fun baselineLines(path: String): List<String> {
    val baselinePath = path.toPath()
    if (!systemFileSystem.exists(baselinePath)) return emptyList()
    return runCatching { systemFileSystem.read(baselinePath) { readUtf8() } }
        .getOrNull()
        ?.let { text -> text.lines().filter { it.isNotBlank() } }
        .orEmpty()
}
