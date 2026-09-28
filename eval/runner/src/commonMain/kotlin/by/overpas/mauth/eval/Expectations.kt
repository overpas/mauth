package by.overpas.mauth.eval

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject

private const val TYPE_FIELD = "type"
private const val RESULT_TYPE = "result"
private const val ASSISTANT_TYPE = "assistant"
private const val TOOL_USE_TYPE = "tool_use"
private const val SKILL_TOOL = "Skill"
private const val SKILL_FIELD = "skill"
private const val READ_TOOL = "Read"
private const val FILE_PATH_FIELD = "file_path"

internal fun String.events(): List<JsonObject> =
    lines()
        .filter { it.isNotBlank() }
        .map { line -> Json.parseToJsonElement(line).jsonObject }

internal val List<JsonObject>.result: JsonObject?
    get() = lastOrNull { event -> event.string(TYPE_FIELD) == RESULT_TYPE }

internal fun Expected.compare(
    rep: Int,
    execution: Execution,
): ExpectationResult =
    ExpectationResult(
        rep = rep,
        skillsUsed = Comparison(expected = skillsUsed, actual = execution.skillsUsed()),
        filesRead = Comparison(expected = filesRead, actual = execution.filesRead()),
    )

internal fun Execution.skillsUsed(): List<String> =
    toolInputs(tool = SKILL_TOOL, field = SKILL_FIELD)

internal fun Execution.filesRead(): List<String> =
    toolInputs(tool = READ_TOOL, field = FILE_PATH_FIELD)
        .map { path -> path.removePrefix("$worktree/") }
        .distinct()

private fun Execution.toolInputs(
    tool: String,
    field: String,
): List<String> =
    events
        .asSequence()
        .filter { event -> event.string(TYPE_FIELD) == ASSISTANT_TYPE }
        .flatMap { event -> event["message"].objectOrNull?.get("content").arrayOrNull.orEmpty() }
        .mapNotNull { block -> block.objectOrNull }
        .filter { block -> block.string(TYPE_FIELD) == TOOL_USE_TYPE && block.string("name") == tool }
        .mapNotNull { block -> block["input"].objectOrNull?.string(field) }
        .distinct()
        .toList()

private fun JsonObject.string(field: String): String? =
    this[field].primitiveOrNull?.contentOrNull
