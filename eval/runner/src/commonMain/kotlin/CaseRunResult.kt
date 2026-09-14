import kotlin.time.Duration

data class CaseRunResult(
    val id: String,
    val case: Case,
    val number: Int,
    val time: Duration,
    val inputTokens: Long,
    val outputTokens: Long,
) {

    constructor(
        case: Case,
        number: Int,
        time: Duration,
        inputTokens: Long,
        outputTokens: Long,
    ) : this(
        id = "${case.id}_run_$number",
        case = case,
        number = number,
        time = time,
        inputTokens = inputTokens,
        outputTokens = outputTokens,
    )
}
