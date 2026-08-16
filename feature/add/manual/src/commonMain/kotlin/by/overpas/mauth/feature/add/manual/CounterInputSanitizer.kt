package by.overpas.mauth.feature.add.manual

/**
 * Turns whatever arrives in the counter field — typed a character at a time, or pasted whole — into
 * either a value the field should now hold or a decision to ignore the edit entirely.
 *
 * An input that is not a plain run of ASCII digits is discarded rather than stripped of its
 * offending characters, so a paste of `"1 234"` is never quietly read as `1234`: it simply does not
 * land. `"."`, `"-"` and `"+"` fail that same digit check.
 *
 * Emptying the field is allowed and reported as `Accepted(null)` — the user has to be able to clear
 * the counter, and it is [CounterValidator] that objects to the field being left that way.
 *
 * Leading zeroes are absorbed rather than refused, which is what lets the initial `0` behave like a
 * placeholder: typing `5` after it makes the field read `"05"`, and that is accepted as `5`.
 */
internal object CounterInputSanitizer {

    fun sanitize(input: String): CounterInput {
        if (input.isEmpty()) return CounterInput.Accepted(null)
        if (input.any { char -> char !in '0'..'9' }) return CounterInput.Discarded
        val counter = input.toLongOrNull() ?: return CounterInput.Discarded
        return CounterInput.Accepted(counter)
    }
}
