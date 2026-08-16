package by.overpas.mauth.feature.add.manual

/** What [CounterInputSanitizer] made of one edit of the counter field. */
internal sealed class CounterInput {

    /**
     * The input is usable, and [counter] is what the field now holds — `null` when the field was
     * emptied, which is a state the user is allowed to reach and the validator then complains about.
     */
    data class Accepted(val counter: Long?) : CounterInput()

    /** The input is not a number at all; the field keeps whatever it held before. */
    data object Discarded : CounterInput()
}
