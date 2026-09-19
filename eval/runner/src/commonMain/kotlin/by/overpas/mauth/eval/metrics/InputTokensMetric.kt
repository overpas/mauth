package by.overpas.mauth.eval.metrics

class InputTokensMetric : Metric() {

    override val name: String =
        "Input Tokens"

    override val measurement: Measurement =
        InputTokensMeasurement()
}
