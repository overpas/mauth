package by.overpas.mauth.eval.metrics

class SuppressedIssuesMetric : Metric() {

    override val name: String =
        "Suppressed Issues"

    override val measurement: Measurement =
        SuppressedIssuesMeasurement()
}
