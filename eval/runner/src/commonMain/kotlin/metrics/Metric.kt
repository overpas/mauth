package metrics

import BaselineEntry
import Case
import kotlinx.serialization.json.JsonObject
import kotlin.math.absoluteValue
import kotlin.math.roundToLong

interface Metric {

    val name: String

    val measurement: Measurement

    fun evaluate(
        case: Case,
        baselineEntriesByCaseId: Map<String, BaselineEntry>,
        executionOutputs: List<JsonObject>,
    ): Result

    data class Result(
        val value: Long,
        val delta: Float?,
    ) {

        override fun toString(): String {
            return "$value,${formatDelta(delta)}"
        }

        private fun formatDelta(delta: Float?): String {
            if (delta == null) return ""
            val tenths = (delta * 1000.0).roundToLong()
            if (tenths == 0L) return "0.0%"
            val sign = if (tenths < 0) "-" else "+"
            val magnitude = tenths.absoluteValue
            return "$sign${magnitude / 10}.${magnitude % 10}%"
        }
    }
}

abstract class PrintableMetric : Metric {

    override fun toString(): String {
        return "$name,$name Δ%"
    }
}
