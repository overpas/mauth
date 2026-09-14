import kotlinx.coroutines.CoroutineScope

interface CaseResulAggregator : CoroutineScope {

    val logDir: String
    val reps: Int
    val aggregator: CaseResulAggregator

    operator fun CaseResulAggregator.plusAssign(caseRunResult: CaseRunResult)
}

class CaseReportBuilder(
    private val coroutineScope: CoroutineScope,
    override val logDir: String,
    override val reps: Int,
) : CaseResulAggregator, CoroutineScope by coroutineScope {

    override val aggregator: CaseResulAggregator = this

    private val results = mutableMapOf<String, CaseRunResult>()

    override fun CaseResulAggregator.plusAssign(caseRunResult: CaseRunResult) {
        results[caseRunResult.case.id] = caseRunResult
    }

    fun build() {
        println(results)
    }
}
