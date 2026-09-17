package metrics

class InputTokensMetric : Metric() {

    override val name: String =
        "Input Tokens"

    override val measurement: Measurement =
        InputTokensMeasurement()
}
