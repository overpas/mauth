package by.overpas.mauth.eval.metrics

import by.overpas.mauth.eval.Detekt

internal class DetektWarningsMetric(detekt: Detekt) : Metric() {

    override val name: String =
        "Detekt Warnings"

    override val measurement: Measurement =
        DetektWarningsMeasurement(detekt)
}
