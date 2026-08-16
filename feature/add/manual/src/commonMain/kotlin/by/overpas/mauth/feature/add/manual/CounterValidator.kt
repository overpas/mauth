package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.feature.add.manual.di.AddManualScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal interface CounterValidator {

    fun validate(counter: Long?): CounterError?

    @Inject
    @ContributesBinding(AddManualScope::class)
    class Impl : CounterValidator {

        override fun validate(counter: Long?): CounterError? {
            return if (counter == null) {
                CounterError.Empty
            } else if (counter !in MIN_COUNTER..MAX_COUNTER) {
                CounterError.OutOfRange
            } else {
                null
            }
        }
    }

    companion object {

        const val MIN_COUNTER = 0L
        const val MAX_COUNTER = Int.MAX_VALUE.toLong()
    }
}
