import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import okio.FileSystem
import okio.Path.Companion.toPath
import kotlin.math.absoluteValue
import kotlin.math.roundToLong
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.Uuid

private const val USAGE_MESSAGE = "usage: runner <golden_set.json> <repetitions> [--baseline]"
private const val BASELINE_FLAG = "--baseline"
private const val BASELINE_FILE_PATH = "baseline.csv"

private val json = Json

fun main(args: Array<String>) {
    val positionalArgs = args.filterNot { it.startsWith("--") }
    val baseline = BASELINE_FLAG in args
    val goldenSet = positionalArgs.firstOrNull() ?: error(USAGE_MESSAGE)
    val reps = runCatching { positionalArgs[1].toInt() }.getOrNull() ?: error(USAGE_MESSAGE)
    val cases: List<Case> = FileSystem.SYSTEM
        .read(goldenSet.toPath()) {
            readUtf8()
        }
        .let(json::decodeFromString)
    val runId = Uuid.random().toHexString()
    val logDir = "build/eval/claude-logs/$runId"
    runBlocking {
        withContext(Dispatchers.IO) {
            val results = CaseResultBuilder(this, logDir, reps).apply {
                cases.forEach { case ->
                    evaluateCase(case)
                }
            }.build()
            generateReport(logDir, results, baseline)
        }
    }
}

private suspend fun CaseResultAggregator.evaluateCase(case: Case) {
    val outputPath = "$logDir/${case.id}"
    "mkdir -p \"$outputPath\"".exec()
    (1..reps).map { rep ->
        launch {
            val outputFilePath = "$outputPath/$rep.json"
            aggregator += runCase(
                outputFilePath = outputFilePath,
                case = case,
                rep = rep,
            )
        }
    }.joinAll()
}

private fun runCase(outputFilePath: String, case: Case, rep: Int): CaseRunResult {
    $$"""
        CLAUDE_CODE_DISABLE_AUTO_MEMORY=1 claude -p "$${case.input}" --output-format json --no-session-persistence > "$$outputFilePath"
    """.trimIndent().exec()
    val output = FileSystem.SYSTEM.read(outputFilePath.toPath()) { readUtf8() }
    val outputElement = json.parseToJsonElement(output).jsonObject
    val durationElement = outputElement["duration_ms"]!!
    val usageElement = outputElement["usage"]!!.jsonObject
    return CaseRunResult(
        case = case,
        number = rep,
        time = durationElement.jsonPrimitive.long.milliseconds,
        inputTokens = usageElement["input_tokens"]!!.jsonPrimitive.long,
        outputTokens = usageElement["output_tokens"]!!.jsonPrimitive.long,
    )
}

private fun generateReport(logDir: String, results: List<CaseAvgResult>, baseline: Boolean) {
    val previous = readBaseline(BASELINE_FILE_PATH)
    val outputFilePath = if (baseline) BASELINE_FILE_PATH else "$logDir/report.csv"
    FileSystem.SYSTEM.write(outputFilePath.toPath()) {
        writeUtf8("$REPORT_HEADER\n")
        results.forEach { result ->
            with(result) {
                val previousEntry = previous[case.id]
                val timeMillis = time.inWholeMilliseconds
                writeUtf8(
                    "${case.id}," +
                        "$timeMillis,${formatDelta(timeMillis, previousEntry?.time)}," +
                        "$inputTokens,${formatDelta(inputTokens, previousEntry?.inputTokens)}," +
                        "$outputTokens,${formatDelta(outputTokens, previousEntry?.outputTokens)}\n"
                )
            }
        }
    }
}

private fun formatDelta(current: Long, baseline: Long?): String {
    if (baseline == null || baseline == 0L) return ""
    val tenths = ((current - baseline) * 1000.0 / baseline).roundToLong()
    if (tenths == 0L) return "0.0%"
    val sign = if (tenths < 0) "-" else "+"
    val magnitude = tenths.absoluteValue
    return "$sign${magnitude / 10}.${magnitude % 10}%"
}

expect fun String.exec(
    trim: Boolean = true,
    redirectStderr: Boolean = true
): String
