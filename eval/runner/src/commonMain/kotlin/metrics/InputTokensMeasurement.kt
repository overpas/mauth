package metrics

import Case
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.longOrNull

private const val UNCACHED_FIELD = "input_tokens"

private val CACHED_FIELDS = listOf(
    "cache_creation_input_tokens",
    "cache_read_input_tokens",
)

class InputTokensMeasurement : Measurement {

    override operator fun invoke(
        case: Case,
        rep: Int,
        output: JsonObject,
    ): Long? {
        val usage = output["usage"] as? JsonObject ?: return null
        val uncached = usage.tokens(UNCACHED_FIELD) ?: return null
        return uncached + CACHED_FIELDS.sumOf { field -> usage.tokens(field) ?: 0L }
    }

    private fun JsonObject.tokens(field: String): Long? =
        (this[field] as? JsonPrimitive)?.longOrNull
}
