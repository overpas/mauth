package by.overpas.mauth.feature.add.manual

internal object CounterValidator {

    private const val MIN = 0L
    private const val MAX = Int.MAX_VALUE.toLong()

    fun validate(counter: Long): CounterError? =
        if (counter !in MIN..MAX) {
            CounterError.OutOfRange(min = MIN, max = MAX)
        } else {
            null
        }
}
