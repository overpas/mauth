package by.overpas.mauth.eval.metrics

import by.overpas.mauth.eval.Case
import by.overpas.mauth.eval.Execution
import by.overpas.mauth.eval.objectOrNull
import by.overpas.mauth.eval.primitiveOrNull
import kotlinx.serialization.json.longOrNull

class OutputTokensMeasurement : Measurement {

    override operator fun invoke(
        case: Case,
        rep: Int,
        execution: Execution,
    ): Long? {
        val usage = execution.output["usage"].objectOrNull ?: return null
        return usage["output_tokens"].primitiveOrNull?.longOrNull
    }
}
