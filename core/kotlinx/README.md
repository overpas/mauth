# core:kotlinx

Holds the small additions to the Kotlin standard library and the kotlinx libraries that more than
one module needs. It supplies the reading of the current time through the graph, so that anything
that depends on the clock can be given a fixed clock in a test, and it holds the helpers that
combine `Result` values.
