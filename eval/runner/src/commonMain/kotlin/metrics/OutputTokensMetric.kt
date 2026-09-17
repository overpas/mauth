package metrics

class OutputTokensMetric : Metric() {

    override val name: String =
        "Output Tokens"

    override val measurement: Measurement =
        OutputTokensMeasurement()
}
