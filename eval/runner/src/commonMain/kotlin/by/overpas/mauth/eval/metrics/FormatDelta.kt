package by.overpas.mauth.eval.metrics

import kotlin.math.absoluteValue
import kotlin.math.roundToLong

internal fun formatDelta(delta: Float?): String {
    val tenths = delta?.let { (it * 1000.0).roundToLong() }
    return when {
        tenths == null -> {
            ""
        }

        tenths == 0L -> {
            "0.0%"
        }

        else -> {
            val sign = if (tenths < 0) "-" else "+"
            val magnitude = tenths.absoluteValue
            "$sign${magnitude / 10}.${magnitude % 10}%"
        }
    }
}
