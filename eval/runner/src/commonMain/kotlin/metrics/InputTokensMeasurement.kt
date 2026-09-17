package metrics

import Case
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long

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
    ): Long {
        val usage = output["usage"]!!.jsonObject
        return INPUT_TOKEN_FIELDS.sumOf { field ->
            usage[field]?.jsonPrimitive?.long ?: 0L
        }
    }
}
