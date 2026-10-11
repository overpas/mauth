package by.overpas.mauth.feature.add.manual

internal sealed interface CounterError {

    data class OutOfRange(
        val min: Long,
        val max: Long,
    ) : CounterError
}
