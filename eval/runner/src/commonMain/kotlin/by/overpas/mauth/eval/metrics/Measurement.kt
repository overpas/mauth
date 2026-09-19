package by.overpas.mauth.eval.metrics

import by.overpas.mauth.eval.Case
import kotlinx.serialization.json.JsonObject

interface Measurement {

    operator fun invoke(
        case: Case,
        rep: Int,
        output: JsonObject,
    ): Long?
}
