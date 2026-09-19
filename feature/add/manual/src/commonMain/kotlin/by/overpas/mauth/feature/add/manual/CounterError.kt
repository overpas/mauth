package by.overpas.mauth.feature.add.manual

sealed class CounterError {

    data object Empty : CounterError()

    data class OutOfRange(
        val min: Long,
        val max: Long,
    ) : CounterError()
}
