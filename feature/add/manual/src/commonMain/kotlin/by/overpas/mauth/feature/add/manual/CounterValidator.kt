package by.overpas.mauth.feature.add.manual

internal object CounterValidator {

    private val RANGE = 0L..Int.MAX_VALUE.toLong()

    fun isValid(counter: Long): Boolean =
        counter in RANGE
}
