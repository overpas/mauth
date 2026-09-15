import kotlinx.coroutines.CoroutineScope
import kotlin.time.Duration.Companion.milliseconds

interface CaseResultAggregator : CoroutineScope {

    val logDir: String
    val reps: Int
    val aggregator: CaseResultAggregator

    operator fun CaseResultAggregator.plusAssign(caseRunResult: CaseRunResult)
}

class CaseResultBuilder(
    private val coroutineScope: CoroutineScope,
    override val logDir: String,
    override val reps: Int,
) : CaseResultAggregator, CoroutineScope by coroutineScope {

    override val aggregator: CaseResultAggregator = this

    private val results = mutableMapOf<String, CaseRunResult>()

    override fun CaseResultAggregator.plusAssign(caseRunResult: CaseRunResult) {
        results[caseRunResult.case.id] = caseRunResult
    }

    fun build(): List<CaseAvgResult> {
        return results.values
            .groupBy { it.case }
            .map { (case, results) ->
                CaseAvgResult(
                    case = case,
                    time = results.map { it.time.inWholeMilliseconds }.average().milliseconds,
                    inputTokens = results.map { it.inputTokens }.average().toLong(),
                    outputTokens = results.map { it.outputTokens }.average().toLong(),
                )
            }
            .sortedBy { it.case.id }
    }
}
