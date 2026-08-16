package by.overpas.mauth.feature.add.manual

sealed class CounterError {

    data object Empty : CounterError()

    data object OutOfRange : CounterError()
}
