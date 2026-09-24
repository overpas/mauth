package by.overpas.mauth.eval.metrics

class DetektWarningsMetric : Metric() {

    override val name: String =
        "Detekt Warnings"

    override val measurement: Measurement =
        DetektWarningsMeasurement()
}
