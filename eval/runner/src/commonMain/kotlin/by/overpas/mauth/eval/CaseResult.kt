package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.Metric

internal data class CaseResult(
    val metrics: List<Metric.Result>,
    val expectations: List<ExpectationResult>,
)
