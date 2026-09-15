import kotlin.time.Duration

data class CaseAvgResult(
    val case: Case,
    val time: Duration,
    val inputTokens: Long,
    val outputTokens: Long,
)
