package by.overpas.mauth.feature.add.manual

internal object CounterInputSanitizer {

    fun sanitize(input: String): CounterInput {
        if (input.isEmpty()) return CounterInput.Accepted(null)
        if (input.any { char -> char !in '0'..'9' }) return CounterInput.Discarded
        val counter = input.toLongOrNull() ?: return CounterInput.Discarded
        return CounterInput.Accepted(counter)
    }
}
