package metrics

import Case
import kotlinx.serialization.json.JsonObject

interface Measurement {

    operator fun invoke(
        case: Case,
        rep: Int,
        output: JsonObject,
    ): Long?
}
