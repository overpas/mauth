package by.overpas.mauth.eval.metrics

import by.overpas.mauth.eval.Case
import by.overpas.mauth.eval.Execution
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.longOrNull

class TimeMeasurement : Measurement {

    override operator fun invoke(
        case: Case,
        rep: Int,
        execution: Execution,
    ): Long? =
        (execution.output["duration_ms"] as? JsonPrimitive)?.longOrNull
}
