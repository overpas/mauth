package by.overpas.mauth.eval

import kotlinx.serialization.json.JsonObject

data class Execution(
    val output: JsonObject,
    val changedLines: Long,
)
