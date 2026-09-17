import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import metrics.InputTokensMetric
import metrics.Metric
import metrics.OutputTokensMetric
import metrics.TimeMetric
import okio.FileSystem
import okio.Path.Companion.toPath
import kotlin.uuid.Uuid

private const val USAGE_MESSAGE = "usage: runner <golden_set.json> <repetitions> [--baseline]"
private const val BASELINE_FLAG = "--baseline"
private const val BASELINE_FILE_PATH = "baseline.csv"

private val json = Json

private val metrics = listOf(
    TimeMetric(),
    InputTokensMetric(),
    OutputTokensMetric(),
)

fun main(args: Array<String>) {
    val positionalArgs = args.filterNot { it.startsWith("--") }
    val baselineEnabled = BASELINE_FLAG in args
    val goldenSet = positionalArgs.firstOrNull() ?: error(USAGE_MESSAGE)
    val reps = runCatching { positionalArgs[1].toInt() }.getOrNull()?.takeIf { it > 0 }
        ?: error(USAGE_MESSAGE)
    val cases: List<Case> = FileSystem.SYSTEM
        .read(goldenSet.toPath()) {
            readUtf8()
        }
        .let(json::decodeFromString)
    val runId = Uuid.random().toHexString()
    val logDir = "build/eval/claude-logs/$runId"
    val baseline = readBaseline(BASELINE_FILE_PATH, metrics)
    runBlocking {
        withContext(Dispatchers.IO) {
            val caseMetricResults = cases.associateWith { case ->
                val outputPath = "$logDir/${case.id}"
                "mkdir -p \"$outputPath\"".exec()
                val executionOutputs = (1..reps)
                    .map { rep ->
                        async {
                            runCase(
                                outputFilePath = "$outputPath/$rep.json",
                                errorFilePath = "$outputPath/$rep.stderr.log",
                                case = case,
                            )
                        }
                    }
                    .awaitAll()
                val succeededOutputs = succeededOutputs(case, executionOutputs)
                metrics.map { metric ->
                    metric.evaluate(
                        case = case,
                        baselineEntriesByCaseId = baseline,
                        executionOutputs = succeededOutputs,
                    )
                }
            }
            generateReport(
                logDir = logDir,
                metrics = metrics,
                caseMetricResults = caseMetricResults,
                baseline = baselineEnabled,
            )
        }
    }
}

private val JsonObject.isError: Boolean
    get() = this["is_error"]?.jsonPrimitive?.booleanOrNull != false

private fun succeededOutputs(case: Case, executionOutputs: List<JsonObject>): List<JsonObject> {
    val succeeded = executionOutputs.filterNot(JsonObject::isError)
    val failedCount = executionOutputs.size - succeeded.size
    if (succeeded.isEmpty()) error("Every repetition of ${case.id} failed")
    if (failedCount > 0) {
        println("${case.id}: $failedCount of ${executionOutputs.size} repetitions failed, excluded")
    }
    return succeeded
}

private fun runCase(outputFilePath: String, errorFilePath: String, case: Case): JsonObject {
    val output = $$"""
        CLAUDE_CODE_DISABLE_AUTO_MEMORY=1 claude -p "$${case.input}" --output-format json --no-session-persistence 2> "$$errorFilePath"
    """.trimIndent().exec(redirectStderr = false)
    FileSystem.SYSTEM.write(outputFilePath.toPath()) { writeUtf8(output) }
    return json.parseToJsonElement(output).jsonObject
}

private fun generateReport(
    logDir: String,
    metrics: List<Metric>,
    caseMetricResults: Map<Case, List<Metric.Result>>,
    baseline: Boolean,
) {
    val outputFilePath = if (baseline) BASELINE_FILE_PATH else "$logDir/report.csv"
    FileSystem.SYSTEM.write(outputFilePath.toPath()) {
        val header = (listOf(CASE_COLUMN) + metrics.map(Any::toString)).joinToString(",")
        writeUtf8("$header\n")
        caseMetricResults.forEach { (case, metricResults) ->
            val line = (listOf(case.id) + metricResults.map(Any::toString)).joinToString(",")
            writeUtf8("$line\n")
        }
    }
}

expect fun String.exec(
    trim: Boolean = true,
    redirectStderr: Boolean = true
): String
