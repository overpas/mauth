package by.overpas.mauth.feature.add.manual

internal object CounterInputSanitizer {

    fun sanitize(input: String): CounterInput =
        when {
            input.isEmpty() -> CounterInput.Accepted(0L)

            input.any { char -> char !in '0'..'9' } -> CounterInput.Discarded

            else -> input.toLongOrNull()
                ?.takeIf { counter -> CounterValidator.validate(counter) == null }
                ?.let { counter -> CounterInput.Accepted(counter) }
                ?: CounterInput.Discarded
        }
}
