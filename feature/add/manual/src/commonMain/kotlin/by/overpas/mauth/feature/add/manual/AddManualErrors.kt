package by.overpas.mauth.feature.add.manual

internal data class AddManualErrors(
    val nameError: NameError?,
    val secretError: SecretError?,
    val counterError: CounterError?,
) {

    val isEmpty: Boolean
        get() = nameError == null && secretError == null && counterError == null
}
