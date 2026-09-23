package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.Metric
import okio.FileSystem
import okio.Path.Companion.toPath

const val CASE_COLUMN = "Case"

class BaselineEntry(private val valuesByMetricName: Map<String, Long>) {

    operator fun get(metricName: String): Long? = valuesByMetricName[metricName]
}

fun readBaseline(
    path: String,
    metrics: List<Metric>,
): Map<String, BaselineEntry> {
    val lines = baselineLines(path)
    val header = lines.firstOrNull()?.split(",").orEmpty()
    val caseIndex = header.indexOf(CASE_COLUMN)
    val indicesByMetricName = metrics.associate { metric ->
        metric.name to header.indexOf(metric.name)
    }
    if (caseIndex < 0 || indicesByMetricName.values.any { it < 0 }) return emptyMap()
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
    val values = metricValues(columns, indicesByMetricName)
    return if (id == null || values == null) null else id to BaselineEntry(values)
}

private fun metricValues(
    columns: List<String>,
    indicesByMetricName: Map<String, Int>,
): Map<String, Long>? {
    val values = mutableMapOf<String, Long>()
    for ((name, index) in indicesByMetricName) {
        values[name] = columns.getOrNull(index)?.toLongOrNull() ?: return null
    }
    return values
}

private fun baselineLines(path: String): List<String> {
    val baselinePath = path.toPath()
    if (!FileSystem.SYSTEM.exists(baselinePath)) return emptyList()
    return runCatching { FileSystem.SYSTEM.read(baselinePath) { readUtf8() } }
        .getOrNull()
        ?.let { text -> text.lines().filter { it.isNotBlank() } }
        .orEmpty()
}
