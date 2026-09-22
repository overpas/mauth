package by.overpas.mauth.eval.metrics

import by.overpas.mauth.eval.BaselineEntry
import by.overpas.mauth.eval.Case
import by.overpas.mauth.eval.Execution

abstract class Metric {

    abstract val name: String

    abstract val measurement: Measurement

    fun evaluate(
        case: Case,
        baselineEntriesByCaseId: Map<String, BaselineEntry>,
        executions: List<Execution>,
    ): Result {
        val values = executions.mapIndexedNotNull { i, execution ->
            measurement(case, i + 1, execution)
        }
        if (values.isEmpty()) return Result(value = null, delta = null)
        val avgValue = values.average().toLong()
        val baselineValue = baselineEntriesByCaseId[case.id]?.get(name)?.takeIf { it != 0L }
        return Result(
            value = avgValue,
            delta = baselineValue?.let { (avgValue - it).toFloat() / it },
        )
    }

    override fun toString(): String = "$name,$name Δ%"

    data class Result(
        val value: Long?,
        val delta: Float?,
    ) {

        override fun toString(): String = "${value ?: ""},${formatDelta(delta)}"
    }
}
