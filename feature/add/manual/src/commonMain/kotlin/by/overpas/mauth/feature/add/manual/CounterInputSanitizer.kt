package by.overpas.mauth.feature.add.manual

internal object CounterInputSanitizer {

    fun sanitize(input: String): CounterInput =
        when {
            input.isEmpty() -> CounterInput.Accepted(null)

            input.any { char -> char !in '0'..'9' } -> CounterInput.Discarded

            else -> input.toLongOrNull()
                ?.let { counter -> CounterInput.Accepted(counter) }
                ?: CounterInput.Discarded
        }
}
