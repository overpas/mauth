package metrics

import Case
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.longOrNull

private val INPUT_TOKEN_FIELDS = listOf(
    "input_tokens",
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
        val values = INPUT_TOKEN_FIELDS.mapNotNull { field ->
            (usage[field] as? JsonPrimitive)?.longOrNull
        }
        return values.takeIf { it.isNotEmpty() }?.sum()
    }
}
