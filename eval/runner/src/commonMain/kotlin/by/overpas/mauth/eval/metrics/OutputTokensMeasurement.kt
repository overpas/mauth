package by.overpas.mauth.eval.metrics

import by.overpas.mauth.eval.Case
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.longOrNull

class OutputTokensMeasurement : Measurement {

    override operator fun invoke(
        case: Case,
        rep: Int,
        output: JsonObject,
    ): Long? {
        val usage = output["usage"] as? JsonObject ?: return null
        return (usage["output_tokens"] as? JsonPrimitive)?.longOrNull
    }
}
