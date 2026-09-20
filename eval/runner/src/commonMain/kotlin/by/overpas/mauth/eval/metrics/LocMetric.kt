package by.overpas.mauth.eval.metrics

class LocMetric : Metric() {

    override val name: String =
        "LoC"

    override val measurement: Measurement =
        LocMeasurement()
}
