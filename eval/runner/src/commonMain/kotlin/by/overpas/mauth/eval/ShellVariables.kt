package by.overpas.mauth.eval

private val VARIABLE = Regex("""\$\{?(\w+)}?""")

internal class ShellVariables(private val values: Map<String, List<String>> = emptyMap()) {

    operator fun plus(variable: Pair<String, List<String>>): ShellVariables =
        ShellVariables(values + variable)

    fun expand(word: String): List<String> =
        VARIABLE.find(word)
            ?.let { match ->
                values[match.groupValues[1]]
                    .orEmpty()
                    .flatMap { value -> expand(word.replaceRange(match.range, value)) }
            }
            ?: listOf(word)
}
