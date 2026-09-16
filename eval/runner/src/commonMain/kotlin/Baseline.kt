import okio.FileSystem
import okio.Path.Companion.toPath

private const val CASE_COLUMN = "Case"
private const val TIME_COLUMN = "Time (ms)"
private const val INPUT_TOKENS_COLUMN = "Input Tokens"
private const val OUTPUT_TOKENS_COLUMN = "Output Tokens"

const val REPORT_HEADER =
    "$CASE_COLUMN,$TIME_COLUMN,Time Δ%,$INPUT_TOKENS_COLUMN,$INPUT_TOKENS_COLUMN Δ%," +
        "$OUTPUT_TOKENS_COLUMN,$OUTPUT_TOKENS_COLUMN Δ%"

data class BaselineEntry(
    val time: Long,
    val inputTokens: Long,
    val outputTokens: Long,
)

fun readBaseline(path: String): Map<String, BaselineEntry> {
    val baselinePath = path.toPath()
    if (!FileSystem.SYSTEM.exists(baselinePath)) return emptyMap()
    val lines = runCatching { FileSystem.SYSTEM.read(baselinePath) { readUtf8() } }
        .getOrNull()
        ?.lines()
        ?.filter { it.isNotBlank() }
        ?: return emptyMap()
    val header = lines.firstOrNull()?.split(",") ?: return emptyMap()
    val caseIndex = header.indexOf(CASE_COLUMN)
    val timeIndex = header.indexOf(TIME_COLUMN)
    val inputTokensIndex = header.indexOf(INPUT_TOKENS_COLUMN)
    val outputTokensIndex = header.indexOf(OUTPUT_TOKENS_COLUMN)
    if (caseIndex < 0 || timeIndex < 0 || inputTokensIndex < 0 || outputTokensIndex < 0) {
        return emptyMap()
    }
    return lines.drop(1)
        .mapNotNull { line ->
            val columns = line.split(",")
            val id = columns.getOrNull(caseIndex)?.takeIf { it.isNotBlank() }
            val entry = BaselineEntry(
                time = columns.getOrNull(timeIndex)?.toLongOrNull() ?: return@mapNotNull null,
                inputTokens = columns.getOrNull(inputTokensIndex)?.toLongOrNull()
                    ?: return@mapNotNull null,
                outputTokens = columns.getOrNull(outputTokensIndex)?.toLongOrNull()
                    ?: return@mapNotNull null,
            )
            (id ?: return@mapNotNull null) to entry
        }
        .toMap()
}
