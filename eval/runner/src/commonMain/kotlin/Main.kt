import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import okio.FileSystem
import okio.Path.Companion.toPath
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.Uuid

private const val USAGE_MESSAGE = "usage: runner <golden_set.json> <repetitions>"

private val json = Json

fun main(args: Array<String>) {
    val goldenSet = args.firstOrNull() ?: error(USAGE_MESSAGE)
    val reps = runCatching { args[1].toInt() }.getOrNull() ?: error(USAGE_MESSAGE)
    val cases: List<Case> = FileSystem.SYSTEM
        .read(goldenSet.toPath()) {
            readUtf8()
        }
        .let(json::decodeFromString)
    val runId = Uuid.random().toHexString()
    val logDir = "build/eval/claude-logs/$runId"
    runBlocking {
        withContext(Dispatchers.IO) {
            CaseReportBuilder(this, logDir, reps).apply {
                cases.forEach { case ->
                    evaluateCase(case)
                }
            }.build()
        }
    }
}

private suspend fun CaseResulAggregator.evaluateCase(case: Case) {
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
    val outputElement = json.encodeToJsonElement(output).jsonObject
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

expect fun String.exec(
    trim: Boolean = true,
    redirectStderr: Boolean = true
): String
