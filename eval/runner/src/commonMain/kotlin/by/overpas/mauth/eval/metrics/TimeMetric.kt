package by.overpas.mauth.eval.metrics

class TimeMetric : Metric() {

    override val name: String =
        "Time (ms)"

    override val measurement: Measurement =
        TimeMeasurement()
}
