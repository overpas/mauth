package by.overpas.mauth.eval

internal const val SED_COMMAND = "sed"

private val VALUE_OPTIONS = mapOf(
    "head" to setOf("-n", "-c"),
    "tail" to setOf("-n", "-c"),
    SED_COMMAND to setOf("-e", "-f"),
)

private val SED_SCRIPT_OPTIONS = setOf("-e", "-f")

private val REDIRECT_WITH_TARGET = Regex("""\d*(>>?|<<?-?)""")

private val REDIRECT = Regex("""^\d*[<>]""")

private data class ParsedArgs(
    val options: List<String> = emptyList(),
    val operands: List<String> = emptyList(),
    val isNextSkipped: Boolean = false,
)

internal fun List<String>.fileOperands(command: String): List<String> {
    val valueOptions = VALUE_OPTIONS[command].orEmpty()
    val parsed = fold(ParsedArgs()) { current, arg ->
        when {
            current.isNextSkipped -> {
                current.copy(isNextSkipped = false)
            }

            REDIRECT_WITH_TARGET.matches(arg) -> {
                current.copy(isNextSkipped = true)
            }

            arg.startsWith("-") && arg.length > 1 -> {
                current.copy(options = current.options + arg, isNextSkipped = arg in valueOptions)
            }

            !REDIRECT.containsMatchIn(arg) -> {
                current.copy(operands = current.operands + arg)
            }

            else -> {
                current
            }
        }
    }
    return when {
        command != SED_COMMAND -> parsed.operands
        parsed.options.any { it.startsWith("-i") || it == "--in-place" } -> emptyList()
        parsed.options.any { it in SED_SCRIPT_OPTIONS } -> parsed.operands
        else -> parsed.operands.drop(1)
    }
}
