package by.overpas.mauth.eval

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull

private val json = Json

internal fun countSarifResults(
    sarif: String,
    files: Set<String>,
): Long =
    json.parseToJsonElement(sarif).objectOrNull
        ?.array("runs")
        ?.sumOf { run ->
            run.objectOrNull
                ?.array("results")
                .orEmpty()
                .mapNotNull { it.objectOrNull }
                .count { result ->
                    result.array("suppressions").isNullOrEmpty() && result.uri() in files
                }
                .toLong()
        }
        ?: 0L

private fun JsonObject.uri(): String? =
    array("locations")
        ?.firstOrNull()
        .objectOrNull
        ?.get("physicalLocation")
        .objectOrNull
        ?.get("artifactLocation")
        .objectOrNull
        ?.get("uri")
        .primitiveOrNull
        ?.contentOrNull
