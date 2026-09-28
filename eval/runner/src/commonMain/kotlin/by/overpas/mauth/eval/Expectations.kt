package by.overpas.mauth.eval

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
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
private const val BASH_TOOL = "Bash"
private const val COMMAND_FIELD = "command"
private const val USER_TYPE = "user"
private const val TOOL_RESULT_TYPE = "tool_result"
private const val EXIT_CODE_PREFIX = "Exit code"

internal fun String.events(): List<JsonObject> =
    lines()
        .filter { it.isNotBlank() }
        .map { line -> Json.parseToJsonElement(line).jsonObject }

internal val List<JsonObject>.result: JsonObject?
    get() = lastOrNull { event -> event.string(TYPE_FIELD) == RESULT_TYPE }

internal fun Expected.compare(
    rep: Int,
    execution: Execution,
): ExpectationResult {
    val skills = Comparison(expected = skillsUsed, actual = execution.skillsUsed())
    val files = Comparison(expected = filesRead, actual = execution.filesRead())
    return ExpectationResult(
        rep = rep,
        isPassed = skills.missing.isEmpty() && files.missing.isEmpty(),
        skillsUsed = skills,
        filesRead = files,
    )
}

internal fun Execution.skillsUsed(): List<String> =
    toolInputs(tool = SKILL_TOOL, field = SKILL_FIELD)

internal fun Execution.filesRead(): List<String> =
    (toolInputs(tool = READ_TOOL, field = FILE_PATH_FIELD) + bashFilesRead(executedCommands(), worktree))
        .map { path -> path.removePrefix("$worktree/") }
        .distinct()

private fun Execution.toolInputs(
    tool: String,
    field: String,
): List<String> =
    toolUses(tool)
        .mapNotNull { block -> block.input(field) }
        .distinct()
        .toList()

private fun Execution.executedCommands(): List<String> {
    val blockedIds = blocks(eventType = USER_TYPE, blockType = TOOL_RESULT_TYPE)
        .filter { block -> block.isBlocked }
        .mapNotNull { block -> block.string("tool_use_id") }
        .toSet()
    return toolUses(BASH_TOOL)
        .filter { block -> block.string("id") !in blockedIds }
        .mapNotNull { block -> block.input(COMMAND_FIELD) }
        .toList()
}

private fun Execution.toolUses(tool: String): Sequence<JsonObject> =
    blocks(eventType = ASSISTANT_TYPE, blockType = TOOL_USE_TYPE)
        .filter { block -> block.string("name") == tool }

private fun Execution.blocks(
    eventType: String,
    blockType: String,
): Sequence<JsonObject> =
    events
        .asSequence()
        .filter { event -> event.string(TYPE_FIELD) == eventType }
        .flatMap { event -> event["message"].objectOrNull?.get("content").arrayOrNull.orEmpty() }
        .mapNotNull { block -> block.objectOrNull }
        .filter { block -> block.string(TYPE_FIELD) == blockType }

private val JsonObject.isBlocked: Boolean
    get() = this["is_error"].primitiveOrNull?.booleanOrNull == true &&
        resultText?.startsWith(EXIT_CODE_PREFIX) != true

private val JsonObject.resultText: String?
    get() = this["content"].let { content ->
        content.primitiveOrNull?.contentOrNull
            ?: content.arrayOrNull?.firstOrNull()?.objectOrNull?.string("text")
    }

private fun JsonObject.input(field: String): String? =
    this["input"].objectOrNull?.string(field)

private fun JsonObject.string(field: String): String? =
    this[field].primitiveOrNull?.contentOrNull
