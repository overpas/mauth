package by.overpas.mauth.eval

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

internal val JsonElement?.objectOrNull: JsonObject?
    get() = if (this is JsonObject) this else null

internal val JsonElement?.arrayOrNull: JsonArray?
    get() = if (this is JsonArray) this else null

internal val JsonElement?.primitiveOrNull: JsonPrimitive?
    get() = if (this is JsonPrimitive) this else null

internal fun JsonObject.array(name: String): JsonArray? =
    this[name].arrayOrNull

internal fun JsonObject.input(field: String): String? =
    this["input"].objectOrNull?.string(field)

internal fun JsonObject.string(field: String): String? =
    this[field].primitiveOrNull?.contentOrNull
