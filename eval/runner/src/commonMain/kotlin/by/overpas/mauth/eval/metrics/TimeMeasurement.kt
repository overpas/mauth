package by.overpas.mauth.eval.metrics

import by.overpas.mauth.eval.Case
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.longOrNull

class TimeMeasurement : Measurement {

    override operator fun invoke(
        case: Case,
        rep: Int,
        output: JsonObject,
    ): Long? = (output["duration_ms"] as? JsonPrimitive)?.longOrNull
}
