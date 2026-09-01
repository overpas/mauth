package by.overpas.mauth.feature.add.manual

import dev.zacsweers.metro.Inject

@Inject
internal class CounterValidator {

    fun validate(counter: Long?): CounterError? {
        return if (counter == null) {
            CounterError.Empty
        } else if (counter !in MIN..MAX) {
            CounterError.OutOfRange(min = MIN, max = MAX)
        } else {
            null
        }
    }

    private companion object {

        const val MIN = 0L
        const val MAX = Int.MAX_VALUE.toLong()
    }
}
