package by.overpas.mauth.eval

import kotlinx.serialization.json.JsonObject

data class Execution(
    val output: JsonObject,
    val events: List<JsonObject>,
    val worktree: String,
    val base: String,
)
