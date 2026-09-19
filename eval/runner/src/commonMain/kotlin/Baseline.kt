import metrics.Metric
import okio.FileSystem
import okio.Path.Companion.toPath

const val CASE_COLUMN = "Case"

data class BaselineEntry(
    private val valuesByMetricName: Map<String, Long>,
) {

    operator fun get(metricName: String): Long? =
        valuesByMetricName[metricName]
}

fun readBaseline(path: String, metrics: List<Metric>): Map<String, BaselineEntry> {
    val lines = baselineLines(path)
    val header = lines.firstOrNull()?.split(",").orEmpty()
    val caseIndex = header.indexOf(CASE_COLUMN)
    val indicesByMetricName = metrics.associate { metric ->
        metric.name to header.indexOf(metric.name)
    }
    if (caseIndex < 0 || indicesByMetricName.values.any { it < 0 }) return emptyMap()
    return lines.drop(1)
        .mapNotNull { line ->
            val columns = line.split(",")
            val id = columns.getOrNull(caseIndex)?.takeIf { it.isNotBlank() }
                ?: return@mapNotNull null
            val values = indicesByMetricName.mapValues { (_, index) ->
                columns.getOrNull(index)?.toLongOrNull() ?: return@mapNotNull null
            }
            id to BaselineEntry(values)
        }
        .toMap()
}

private fun baselineLines(path: String): List<String> {
    val baselinePath = path.toPath()
    if (!FileSystem.SYSTEM.exists(baselinePath)) return emptyList()
    return runCatching { FileSystem.SYSTEM.read(baselinePath) { readUtf8() } }
        .getOrNull()
        ?.lines()
        ?.filter { it.isNotBlank() }
        .orEmpty()
}
