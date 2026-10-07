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

internal fun fileOperands(
    command: String,
    args: List<String>,
): List<String> {
    val options = mutableListOf<String>()
    val operands = mutableListOf<String>()
    val valueOptions = VALUE_OPTIONS[command].orEmpty()
    var index = 0
    while (index < args.size) {
        val arg = args[index]
        when {
            REDIRECT_WITH_TARGET.matches(arg) -> {
                index++
            }

            arg.startsWith("-") && arg.length > 1 -> {
                options += arg
                if (arg in valueOptions) index++
            }

            !REDIRECT.containsMatchIn(arg) -> {
                operands += arg
            }
        }
        index++
    }
    return when {
        command != SED_COMMAND -> operands
        options.any { it.startsWith("-i") || it == "--in-place" } -> emptyList()
        options.any { it in SED_SCRIPT_OPTIONS } -> operands
        else -> operands.drop(1)
    }
}
