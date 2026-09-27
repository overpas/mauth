package by.overpas.mauth.eval.metrics

import by.overpas.mauth.eval.Case
import by.overpas.mauth.eval.Execution
import by.overpas.mauth.eval.objectOrNull
import by.overpas.mauth.eval.primitiveOrNull
import kotlinx.serialization.json.JsonObject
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
        execution: Execution,
    ): Long? =
        execution.output["usage"].objectOrNull?.let { usage ->
            usage.tokens(UNCACHED_FIELD)
                ?.plus(CACHED_FIELDS.sumOf { field -> usage.tokens(field) ?: 0L })
        }

    private fun JsonObject.tokens(field: String): Long? =
        this[field].primitiveOrNull?.longOrNull
}
