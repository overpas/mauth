package metrics

import Case
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long

class TimeMeasurement : Measurement {

    override operator fun invoke(
        case: Case,
        rep: Int,
        output: JsonObject,
    ): Long =
        output["duration_ms"]!!.jsonPrimitive.long
}
