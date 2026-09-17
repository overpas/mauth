package metrics

class TimeMetric : Metric() {

    override val name: String =
        "Time (ms)"

    override val measurement: Measurement =
        TimeMeasurement()
}
