package metrics

import BaselineEntry
import Case
import kotlinx.serialization.json.JsonObject
import kotlin.math.absoluteValue
import kotlin.math.roundToLong

abstract class Metric {

    abstract val name: String

    abstract val measurement: Measurement

    fun evaluate(
        case: Case,
        baselineEntriesByCaseId: Map<String, BaselineEntry>,
        executionOutputs: List<JsonObject>,
    ): Result {
        val values = executionOutputs.mapIndexedNotNull { i, output ->
            measurement(case, i + 1, output)
        }
        if (values.isEmpty()) return Result(value = null, delta = null)
        val avgValue = values.average().toLong()
        val baselineValue = baselineEntriesByCaseId[case.id]?.get(name)?.takeIf { it != 0L }
        return Result(
            value = avgValue,
            delta = baselineValue?.let { (avgValue - it).toFloat() / it },
        )
    }

    override fun toString(): String {
        return "$name,$name Δ%"
    }

    data class Result(
        val value: Long?,
        val delta: Float?,
    ) {

        override fun toString(): String {
            return "${value ?: ""},${formatDelta(delta)}"
        }

        private fun formatDelta(delta: Float?): String {
            val tenths = delta?.let { (it * 1000.0).roundToLong() }
            return when {
                tenths == null -> ""
                tenths == 0L -> "0.0%"
                else -> {
                    val sign = if (tenths < 0) "-" else "+"
                    val magnitude = tenths.absoluteValue
                    "$sign${magnitude / 10}.${magnitude % 10}%"
                }
            }
        }
    }
}
