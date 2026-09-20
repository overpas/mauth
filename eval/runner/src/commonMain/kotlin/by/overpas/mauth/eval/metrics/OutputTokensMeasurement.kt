package by.overpas.mauth.eval.metrics

import by.overpas.mauth.eval.Case
import by.overpas.mauth.eval.Execution
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.longOrNull

class OutputTokensMeasurement : Measurement {

    override operator fun invoke(
        case: Case,
        rep: Int,
        execution: Execution,
    ): Long? {
        val usage = execution.output["usage"] as? JsonObject ?: return null
        return (usage["output_tokens"] as? JsonPrimitive)?.longOrNull
    }
}
