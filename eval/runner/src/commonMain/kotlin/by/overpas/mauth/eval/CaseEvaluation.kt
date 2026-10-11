package by.overpas.mauth.eval

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

internal class CaseEvaluation(private val dispatcher: CoroutineDispatcher = Dispatchers.IO) {

    context(run: Run)
    suspend fun evaluateAll(cases: List<Case>): Map<Case, CaseResult> =
        coroutineScope {
            cases.mapIndexed { index, case ->
                async(dispatcher) {
                    case to case.evaluate(index = index + 1, total = cases.size)
                }
            }
                .awaitAll()
                .toMap()
        }

    context(run: Run)
    private fun Case.evaluate(
        index: Int,
        total: Int,
    ): CaseResult {
        val progress = CaseProgress(case = this, index = index, total = total)
        progress.start()
        "mkdir -p ${run.caseLogDir(this).quoted()}".execOrThrow()
        val repResults = (1..run.reps).mapNotNull { rep ->
            progress.repStart(rep = rep, reps = run.reps)
            Repetition(case = this, number = rep)
                .measure()
                ?.also { result ->
                    result.expectation?.let { expectation ->
                        progress.expectation(rep = rep, reps = run.reps, result = expectation)
                    }
                }
        }
        reportFailedReps(succeeded = repResults.size, total = run.reps)
        val results = run.metrics.mapIndexed { metricIndex, metric ->
            metric.evaluate(
                case = this,
                baselineEntriesByCaseId = run.baseline,
                values = repResults.mapNotNull { result -> result.values[metricIndex] },
            )
        }
        progress.metrics(metrics = run.metrics, results = results)
        return CaseResult(
            metrics = results,
            expectations = repResults.mapNotNull { result -> result.expectation },
        )
    }
}
