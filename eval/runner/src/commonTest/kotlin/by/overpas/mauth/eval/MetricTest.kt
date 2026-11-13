package by.overpas.mauth.eval

import by.overpas.mauth.eval.metrics.LocMetric
import by.overpas.mauth.eval.metrics.Metric
import kotlin.test.Test
import kotlin.test.assertEquals

class MetricTest {

    private val sut = LocMetric()

    private val case = Case(id = "case_1", input = "input")

    @Test
    fun `the value is the average of the repetitions`() {
        val expected = Metric.Result(value = 15L, delta = null)

        val result = sut.evaluate(
            case = case,
            baselineEntriesByCaseId = emptyMap(),
            values = listOf(10L, 20L),
        )

        assertEquals(expected, result)
    }

    @Test
    fun `the delta is relative to the baseline`() {
        val expected = Metric.Result(value = 15L, delta = 0.5f)
        val baseline = mapOf(case.id to BaselineEntry(mapOf(sut.name to 10L)))

        val result = sut.evaluate(
            case = case,
            baselineEntriesByCaseId = baseline,
            values = listOf(15L),
        )

        assertEquals(expected, result)
    }

    @Test
    fun `no values give no result`() {
        val expected = Metric.Result(value = null, delta = null)

        val result = sut.evaluate(
            case = case,
            baselineEntriesByCaseId = emptyMap(),
            values = emptyList(),
        )

        assertEquals(expected, result)
    }

    @Test
    fun `a zero baseline gives no delta`() {
        val expected = Metric.Result(value = 5L, delta = null)
        val baseline = mapOf(case.id to BaselineEntry(mapOf(sut.name to 0L)))

        val result = sut.evaluate(
            case = case,
            baselineEntriesByCaseId = baseline,
            values = listOf(5L),
        )

        assertEquals(expected, result)
    }
}
