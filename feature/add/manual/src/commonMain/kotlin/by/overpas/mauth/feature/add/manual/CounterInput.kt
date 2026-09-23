package by.overpas.mauth.feature.add.manual

internal sealed interface CounterInput {

    data class Accepted(val counter: Long?) : CounterInput

    data object Discarded : CounterInput
}
